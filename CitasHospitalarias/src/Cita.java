public class Cita {
    private static int contador = 1;

    private int idCita;
    private String fecha;
    private String hora;
    private String estado; // "PENDIENTE", "CONFIRMADA", "CANCELADA"
    private Paciente paciente;
    private Medico medico;

    public Cita(String fecha, String hora, Paciente paciente, Medico medico) {
        this.idCita = contador++;
        this.fecha = fecha;
        this.hora = hora;
        this.paciente = paciente;
        this.medico = medico;
        this.estado = "PENDIENTE";
    }

    public int getIdCita() {
        return idCita;
    }

    public String getEstado() {
        return estado;
    }

    public String getFecha() {
        return fecha;
    }

    public String getHora() {
        return hora;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public Medico getMedico() {
        return medico;
    }

    // El estado solo se modifica a través de estos métodos (encapsulamiento)
    public void confirmar() {
        this.estado = "CONFIRMADA";
        System.out.println("Cita #" + idCita + " confirmada para " + fecha + " " + hora);
    }

    public void cancelar() {
        this.estado = "CANCELADA";
        System.out.println("Cita #" + idCita + " cancelada.");
    }

    public void reprogramar(String nuevaFecha, String nuevaHora) {
        this.fecha = nuevaFecha;
        this.hora = nuevaHora;
        this.estado = "PENDIENTE";
        System.out.println("Cita #" + idCita + " reprogramada para " + nuevaFecha + " " + nuevaHora);
    }

    public void mostrarResumen() {
        System.out.println("Cita #" + idCita + " | Paciente: " + paciente.getNombre()
                + " | Medico: " + medico.getNombre()
                + " | " + fecha + " " + hora + " | Estado: " + estado);
    }
}