package controlador;

import modelo.Cita;
import modelo.Medico;
import modelo.Paciente;
import repositorio.ClinicaRepositorio;
import validacion.Validadores;
import vista.ConsolaVista;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class CitaController {
    private final ClinicaRepositorio repo = ClinicaRepositorio.getInstancia();
    private final ConsolaVista vista;

    public CitaController(ConsolaVista vista) {
        this.vista = vista;
    }

    public void ejecutarMenu() {
        int opcion;
        do {
            vista.menuCitas();
            opcion = vista.leerEntero("Elige una opcion: ");
            switch (opcion) {
                case 1: agendar(); break;
                case 2: listar(); break;
                case 3: confirmar(); break;
                case 4: cancelar(); break;
                case 5: reprogramar(); break;
                case 0: break;
                default: vista.mostrarError("Opcion invalida.");
            }
        } while (opcion != 0);
    }

    private void agendar() {
        vista.mostrarTitulo("Agendar cita");
        String dni = vista.leerTexto("DNI del paciente: ", Validadores.DNI);
        Optional<Paciente> paciente = repo.buscarPacientePorDni(dni);
        if (!paciente.isPresent()) {
            vista.mostrarError("Paciente no registrado. Registralo primero en Gestion de pacientes.");
            return;
        }

        List<Medico> medicos = repo.getMedicos();
        for (int i = 0; i < medicos.size(); i++) {
            vista.mostrar((i + 1) + ". " + medicos.get(i).getNombre()
                    + " - " + medicos.get(i).getEspecialidad());
        }
        int n = vista.leerEntero("Elige el medico (numero): ");
        if (n < 1 || n > medicos.size()) {
            vista.mostrarError("Medico invalido.");
            return;
        }
        Medico medico = medicos.get(n - 1);

        LocalDate fecha = LocalDate.parse(vista.leerTexto("Fecha (AAAA-MM-DD): ", Validadores.FECHA_FUTURA));
        LocalTime hora = LocalTime.parse(vista.leerTexto("Hora (HH:mm): ", Validadores.HORA));

        if (medico.tieneCitaEn(fecha, hora, null)) {
            vista.mostrarError("El medico ya tiene una cita en ese horario.");
            return;
        }

        Cita cita = new Cita(fecha, hora, paciente.get(), medico);
        paciente.get().agregarCita(cita);
        medico.recibirCita(cita);
        repo.agregarCita(cita);
        vista.mostrarExito("Cita agendada: " + cita.resumen());
    }

    private void listar() {
        vista.mostrarLista("Citas",
                repo.getCitas().stream().map(Cita::resumen).collect(Collectors.toList()));
    }

    private void confirmar() {
        Optional<Cita> cita = pedirCita();
        if (!cita.isPresent()) return;
        try {
            cita.get().confirmar();
            vista.mostrarExito("Cita confirmada: " + cita.get().resumen());
        } catch (IllegalStateException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    private void cancelar() {
        Optional<Cita> cita = pedirCita();
        if (!cita.isPresent()) return;
        cita.get().cancelar();
        vista.mostrarExito("Cita cancelada: " + cita.get().resumen());
    }

    private void reprogramar() {
        Optional<Cita> cita = pedirCita();
        if (!cita.isPresent()) return;
        LocalDate fecha = LocalDate.parse(vista.leerTexto("Nueva fecha (AAAA-MM-DD): ", Validadores.FECHA_FUTURA));
        LocalTime hora = LocalTime.parse(vista.leerTexto("Nueva hora (HH:mm): ", Validadores.HORA));
        if (cita.get().getMedico().tieneCitaEn(fecha, hora, cita.get())) {
            vista.mostrarError("El medico ya tiene una cita en ese horario.");
            return;
        }
        try {
            cita.get().reprogramar(fecha, hora);
            vista.mostrarExito("Cita reprogramada: " + cita.get().resumen());
        } catch (IllegalStateException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    private Optional<Cita> pedirCita() {
        int id = vista.leerEntero("Numero de cita: ");
        Optional<Cita> cita = repo.buscarCitaPorId(id);
        if (!cita.isPresent()) {
            vista.mostrarError("No existe una cita con ese numero.");
        }
        return cita;
    }
}