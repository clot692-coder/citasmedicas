package modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class Cita {
    private static int contador = 1;

    private final int idCita;
    private LocalDate fecha;
    private LocalTime hora;
    private EstadoCita estado;
    private final Paciente paciente;
    private final Medico medico;

    public Cita(LocalDate fecha, LocalTime hora, Paciente paciente, Medico medico) {
        this.idCita = contador++;
        this.fecha = fecha;
        this.hora = hora;
        this.paciente = paciente;
        this.medico = medico;
        this.estado = EstadoCita.PENDIENTE;
    }

    public int getIdCita() { return idCita; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHora() { return hora; }
    public EstadoCita getEstado() { return estado; }
    public Paciente getPaciente() { return paciente; }
    public Medico getMedico() { return medico; }

    public void confirmar() {
        if (estado == EstadoCita.CANCELADA) {
            throw new IllegalStateException("No se puede confirmar una cita cancelada.");
        }
        estado = EstadoCita.CONFIRMADA;
    }

    public void cancelar() {
        estado = EstadoCita.CANCELADA;
    }

    public void reprogramar(LocalDate nuevaFecha, LocalTime nuevaHora) {
        if (estado == EstadoCita.CANCELADA) {
            throw new IllegalStateException("No se puede reprogramar una cita cancelada.");
        }
        this.fecha = nuevaFecha;
        this.hora = nuevaHora;
        this.estado = EstadoCita.PENDIENTE;
    }

    public String resumen() {
        return "Cita #" + idCita + " | Paciente: " + paciente.getNombre()
                + " | Medico: " + medico.getNombre() + " (" + medico.getEspecialidad() + ")"
                + " | " + fecha + " " + hora + " | " + estado;
    }
}