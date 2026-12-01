import java.util.ArrayList;
import java.util.List;

public class Medico extends Persona {
    private String especialidad;
    private List<String> horarioDisponible;
    private List<Cita> citasAsignadas;

    public Medico(String nombre, String dni, String correo, String telefono, String especialidad) {
        super(nombre, dni, correo, telefono);
        this.especialidad = especialidad;
        this.horarioDisponible = new ArrayList<>();
        this.citasAsignadas = new ArrayList<>();
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public List<String> getHorarioDisponible() {
        return horarioDisponible;
    }

    public void definirDisponibilidad(String bloqueHorario) {
        horarioDisponible.add(bloqueHorario);
        System.out.println("Dr(a). " + getNombre() + " agrego disponibilidad: " + bloqueHorario);
    }

    // Llamado desde Paciente.agendarCita() para registrar la cita del lado del medico
    public void recibirCita(Cita cita) {
        citasAsignadas.add(cita);
    }

    public void atenderCita(Cita cita) {
        cita.confirmar();
        System.out.println("Dr(a). " + getNombre() + " atendio la cita #" + cita.getIdCita());
    }

    // Polimorfismo: sobrescritura del método de Persona
    @Override
    public void mostrarDatos() {
        System.out.println("[MEDICO] Nombre: " + getNombre() + " | DNI: " + getDni()
                + " | Especialidad: " + especialidad + " | Citas asignadas: " + citasAsignadas.size());
    }
}