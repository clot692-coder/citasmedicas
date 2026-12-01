package controlador;

import factory.PacienteFactory;
import modelo.Cita;
import modelo.EstadoCita;
import modelo.Medico;
import modelo.Paciente;
import observer.Observador;
import repositorio.ClinicaRepositorio;
import validacion.Validador;
import validacion.Validadores;
import vista.Campo;
import vista.VentanaPrincipal;
import javax.swing.Timer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class GuiController implements Observador {
    private static final int TOLERANCIA_MIN = 15;   // minutos de espera antes de cancelar por inasistencia

    private final ClinicaRepositorio repo = ClinicaRepositorio.getInstancia();
    private final PacienteFactory factory = new PacienteFactory();
    private final VentanaPrincipal vista;
    private final Set<Integer> asistieron = new HashSet<>();

    // Strategy: a cada campo le toca su propio Validador
    private final Map<Campo, Validador> reglas = new EnumMap<>(Campo.class);

    public GuiController(VentanaPrincipal vista) {
        this.vista = vista;
        repo.agregarObservador(this);

        reglas.put(Campo.NOMBRE, Validadores.NOMBRE);
        reglas.put(Campo.DNI, Validadores.DNI);
        reglas.put(Campo.CORREO, Validadores.CORREO);
        reglas.put(Campo.TELEFONO, Validadores.TELEFONO);
        reglas.put(Campo.FECHA, Validadores.FECHA_FUTURA);
        reglas.put(Campo.HORA, Validadores.HORA);

        // Validacion en vivo: mientras el usuario escribe, cada campo muestra su propio mensaje
        for (Campo c : Campo.values()) {
            vista.onTextoCambiado(c, texto -> {
                if (texto.isEmpty()) {
                    vista.mostrarEstado(c, null);
                } else {
                    vista.mostrarEstado(c, errorDe(c, texto));
                }
            });
        }

        vista.onRegistrar(e -> registrar());
        vista.onLimpiar(e -> { vista.limpiarFormulario(); vista.mostrarAvisoPacientes(null, false); });
        vista.onEliminar(e -> eliminar());
        vista.onAgendar(e -> agendar());
        vista.onConfirmar(e -> confirmar());
        vista.onCancelar(e -> cancelar());
        vista.onAsistio(e -> marcarAsistencia());
        vista.onReprogramar(e -> reprogramar());

        vista.mostrarMedicos(repo.getMedicos());
        refrescar();
        vista.agregarLog("Sistema iniciado. Pacientes cargados: " + repo.getPacientes().size());

        // Revisa las inasistencias al iniciar y luego cada 30 segundos
        new Timer(30_000, e -> revisarInasistencias()).start();
        revisarInasistencias();
    }

    // ---------- Observer ----------
    @Override
    public void actualizar(String evento) {
        vista.agregarLog(evento);
        refrescar();
    }

    private void refrescar() {
        vista.mostrarPacientes(repo.getPacientes());
        vista.mostrarCitas(repo.getCitas());
    }

    // ---------- Validacion por campo ----------
    /** Devuelve el mensaje de error del campo o null si esta correcto. */
    private String errorDe(Campo c, String texto) {
        Validador v = reglas.get(c);
        if (!v.esValido(texto)) {
            return v.mensajeError(texto);
        }
        if (c == Campo.DNI) {
            Optional<Paciente> existente = repo.buscarPacientePorDni(texto);
            if (existente.isPresent()) {
                return "Este DNI ya esta registrado a nombre de " + existente.get().getNombre() + ".";
            }
        }
        return null;
    }

    /** Valida un campo, lo pinta (rojo/verde) y dice si esta bien. */
    private boolean validarCampo(Campo c) {
        String error = errorDe(c, vista.getTexto(c));
        vista.mostrarEstado(c, error);
        return error == null;
    }

    // ---------- Pacientes ----------
    private void registrar() {
        vista.mostrarAvisoPacientes(null, false);
        Campo primerError = null;
        for (Campo c : new Campo[]{Campo.NOMBRE, Campo.DNI, Campo.CORREO, Campo.TELEFONO}) {
            if (!validarCampo(c) && primerError == null) {
                primerError = c;
            }
        }
        if (primerError != null) {
            vista.enfocar(primerError);
            vista.mostrarAvisoPacientes("Revisa los campos marcados en rojo.", true);
            return;
        }

        String seguro = vista.getSeguro().isEmpty() ? "Ninguno" : vista.getSeguro();
        Paciente nuevo = factory.crear(vista.getTexto(Campo.NOMBRE), vista.getTexto(Campo.DNI),
                vista.getTexto(Campo.CORREO), vista.getTexto(Campo.TELEFONO), seguro);   // Factory Method
        repo.agregarPaciente(nuevo);                                                       // notifica a observadores
        vista.limpiarFormulario();
        vista.mostrarAvisoPacientes("Paciente " + nuevo.getNombre() + " registrado correctamente.", false);
    }

    private void eliminar() {
        int fila = vista.getFilaPacienteSeleccionada();
        if (fila < 0) {
            vista.mostrarAvisoPacientes("Selecciona un paciente de la tabla para eliminarlo.", true);
            return;
        }
        Paciente p = repo.getPacientes().get(fila);
        if (vista.confirmar("Eliminar a " + p.getNombre() + " y cancelar sus citas activas?")) {
            for (Cita c : p.getHistorialCitas()) {
                if (c.getEstado() != EstadoCita.CANCELADA) {
                    c.cancelar();
                }
            }
            repo.eliminarPaciente(p);
            vista.mostrarAvisoPacientes("Paciente eliminado.", false);
        }
    }

    // ---------- Citas ----------
    private void agendar() {
        vista.mostrarAvisoCitas(null, false);
        int ip = vista.getIndicePacienteCombo();
        int im = vista.getIndiceMedicoCombo();
        if (ip < 0) {
            vista.mostrarAvisoCitas("Primero registra un paciente en la pestana Pacientes.", true);
            return;
        }
        if (im < 0) {
            vista.mostrarAvisoCitas("Selecciona un medico.", true);
            return;
        }
        boolean fechaOk = validarCampo(Campo.FECHA);
        boolean horaOk = validarCampo(Campo.HORA);
        if (!fechaOk || !horaOk) {
            vista.mostrarAvisoCitas("Revisa los campos marcados en rojo.", true);
            return;
        }

        Paciente paciente = repo.getPacientes().get(ip);
        Medico medico = repo.getMedicos().get(im);
        LocalDate fecha = LocalDate.parse(vista.getTexto(Campo.FECHA));
        LocalTime hora = LocalTime.parse(vista.getTexto(Campo.HORA));

        if (medico.tieneCitaEn(fecha, hora, null)) {
            vista.mostrarAvisoCitas(medico.getNombre() + " ya tiene una cita ese dia a las " + hora + ". Elige otra hora.", true);
            return;
        }
        Cita cita = new Cita(fecha, hora, paciente, medico);
        paciente.agregarCita(cita);
        medico.recibirCita(cita);
        repo.agregarCita(cita);                                    // notifica a observadores
        vista.mostrarAvisoCitas("Cita #" + cita.getIdCita() + " agendada correctamente.", false);
    }

    private void confirmar() {
        Cita c = citaSeleccionada();
        if (c == null) return;
        try {
            c.confirmar();
            repo.notificarObservadores("Cita #" + c.getIdCita() + " CONFIRMADA. Aviso enviado a "
                    + c.getPaciente().getCorreo());
            vista.mostrarAvisoCitas("Cita #" + c.getIdCita() + " confirmada.", false);
        } catch (IllegalStateException e) {
            vista.mostrarAvisoCitas(e.getMessage(), true);
        }
    }

    private void cancelar() {
        Cita c = citaSeleccionada();
        if (c == null) return;
        c.cancelar();
        repo.notificarObservadores("Cita #" + c.getIdCita() + " CANCELADA. Aviso enviado a "
                + c.getPaciente().getCorreo());
        vista.mostrarAvisoCitas("Cita #" + c.getIdCita() + " cancelada.", false);
    }

    // ---------- Inasistencias ----------
    /** Cancela las citas cuyo paciente no llego pasados TOLERANCIA_MIN minutos. Libera el horario del medico. */
    private void revisarInasistencias() {
        LocalDateTime ahora = LocalDateTime.now();
        for (Cita c : new ArrayList<>(repo.getCitas())) {
            if (c.getEstado() == EstadoCita.CANCELADA || asistieron.contains(c.getIdCita())) {
                continue;
            }
            LocalDateTime limite = LocalDateTime.of(c.getFecha(), c.getHora()).plusMinutes(TOLERANCIA_MIN);
            if (ahora.isAfter(limite)) {
                c.cancelar();
                repo.notificarObservadores("Cita #" + c.getIdCita() + " CANCELADA por inasistencia ("
                        + c.getPaciente().getNombre() + " no lleg\u00f3). Horario liberado; puede reprogramarse.");
            }
        }
    }

    private void marcarAsistencia() {
        Cita c = citaSeleccionada();
        if (c == null) return;
        if (c.getEstado() == EstadoCita.CANCELADA) {
            vista.mostrarAvisoCitas("Esa cita ya est\u00e1 cancelada. Usa Reprogramar.", true);
            return;
        }
        asistieron.add(c.getIdCita());
        repo.notificarObservadores("Cita #" + c.getIdCita() + ": el paciente "
                + c.getPaciente().getNombre() + " asisti\u00f3.");
        vista.mostrarAvisoCitas("Asistencia registrada en la cita #" + c.getIdCita() + ".", false);
    }

    private void reprogramar() {
        Cita c = citaSeleccionada();
        if (c == null) return;
        if (c.getEstado() != EstadoCita.CANCELADA) {
            vista.mostrarAvisoCitas("Solo se reprograman citas canceladas.", true);
            return;
        }
        int ip = repo.getPacientes().indexOf(c.getPaciente());
        int im = repo.getMedicos().indexOf(c.getMedico());
        if (ip < 0 || im < 0) {
            vista.mostrarAvisoCitas("El paciente o el m\u00e9dico ya no existe en el sistema.", true);
            return;
        }
        vista.prepararReprogramacion(ip, im);
        vista.mostrarAvisoCitas("Elige la nueva fecha y hora y pulsa Agendar cita.", false);
    }

    private Cita citaSeleccionada() {
        int fila = vista.getFilaCitaSeleccionada();
        if (fila < 0) {
            vista.mostrarAvisoCitas("Selecciona una cita de la tabla.", true);
            return null;
        }
        List<Cita> citas = repo.getCitas();
        return citas.get(fila);
    }
}