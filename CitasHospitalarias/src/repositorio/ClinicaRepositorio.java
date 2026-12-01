package repositorio;

import modelo.Cita;
import modelo.Medico;
import modelo.Paciente;
import modelo.Persona;
import observer.Observador;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ClinicaRepositorio {
    private static ClinicaRepositorio instancia;

    private final List<Paciente> pacientes = new ArrayList<>();
    private final List<Medico> medicos = new ArrayList<>();
    private final List<Persona> personal = new ArrayList<>();
    private final List<Cita> citas = new ArrayList<>();
    private final List<Observador> observadores = new ArrayList<>();

    private ClinicaRepositorio() { }

    public static synchronized ClinicaRepositorio getInstancia() {
        if (instancia == null) {
            instancia = new ClinicaRepositorio();
        }
        return instancia;
    }

    // ----- Observer: el repositorio es el SUJETO que avisa los cambios -----
    public void agregarObservador(Observador o) { observadores.add(o); }

    public void notificarObservadores(String evento) {
        for (Observador o : observadores) {
            o.actualizar(evento);
        }
    }

    public void agregarPaciente(Paciente p) {
        pacientes.add(p);
        notificarObservadores("Paciente registrado: " + p.getNombre() + " (DNI " + p.getDni() + ")");
    }

    public boolean eliminarPaciente(Paciente p) {
        boolean eliminado = pacientes.remove(p);
        if (eliminado) {
            notificarObservadores("Paciente eliminado: " + p.getNombre());
        }
        return eliminado;
    }

    public List<Paciente> getPacientes() { return Collections.unmodifiableList(pacientes); }

    public Optional<Paciente> buscarPacientePorDni(String dni) {
        return pacientes.stream().filter(p -> p.getDni().equals(dni)).findFirst();
    }

    public void agregarMedico(Medico m) { medicos.add(m); }
    public List<Medico> getMedicos() { return Collections.unmodifiableList(medicos); }
    public void agregarPersonal(Persona p) { personal.add(p); }

    public List<Persona> getTodasLasPersonas() {
        List<Persona> todas = new ArrayList<>(personal);
        todas.addAll(medicos);
        todas.addAll(pacientes);
        return todas;
    }

    public void agregarCita(Cita c) {
        citas.add(c);
        notificarObservadores("Cita agendada: " + c.resumen());
    }

    public List<Cita> getCitas() { return Collections.unmodifiableList(citas); }

    public Optional<Cita> buscarCitaPorId(int id) {
        return citas.stream().filter(c -> c.getIdCita() == id).findFirst();
    }
}