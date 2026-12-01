package modelo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Medico extends Persona {
    private final String especialidad;
    private final List<String> horarioDisponible = new ArrayList<>();
    private final List<Cita> citasAsignadas = new ArrayList<>();

    public Medico(String nombre, String dni, String correo, String telefono, String especialidad) {
        super(nombre, dni, correo, telefono);
        this.especialidad = especialidad;
    }

    public String getEspecialidad() { return especialidad; }
    public List<String> getHorarioDisponible() { return horarioDisponible; }
    public void definirDisponibilidad(String bloque) { horarioDisponible.add(bloque); }
    public void recibirCita(Cita cita) { citasAsignadas.add(cita); }

    public boolean tieneCitaEn(LocalDate fecha, LocalTime hora, Cita ignorar) {
        for (Cita c : citasAsignadas) {
            if (c != ignorar && c.getEstado() != EstadoCita.CANCELADA
                    && c.getFecha().equals(fecha) && c.getHora().equals(hora)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getRol() { return "MEDICO"; }

    @Override
    public String descripcion() {
        return super.descripcion() + " | Especialidad: " + especialidad
                + " | Citas asignadas: " + citasAsignadas.size();
    }
}