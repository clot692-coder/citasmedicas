package modelo;

import java.util.ArrayList;
import java.util.List;

public class Paciente extends Persona {
    private String seguroMedico;
    private final List<Cita> historialCitas = new ArrayList<>();

    public Paciente(String nombre, String dni, String correo, String telefono, String seguroMedico) {
        super(nombre, dni, correo, telefono);
        this.seguroMedico = seguroMedico;
    }

    public String getSeguroMedico() { return seguroMedico; }
    public void setSeguroMedico(String seguroMedico) { this.seguroMedico = seguroMedico; }

    public List<Cita> getHistorialCitas() { return historialCitas; }
    public void agregarCita(Cita cita) { historialCitas.add(cita); }

    @Override
    public String getRol() { return "PACIENTE"; }

    @Override
    public String descripcion() {
        return super.descripcion() + " | Seguro: " + seguroMedico
                + " | Citas: " + historialCitas.size();
    }
}