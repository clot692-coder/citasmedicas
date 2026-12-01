import java.util.ArrayList;
import java.util.List;

public class Paciente extends Persona {
    private String seguroMedico;
    private List<Cita> historialCitas;

    public Paciente(String nombre, String dni, String correo, String telefono, String seguroMedico) {
        super(nombre, dni, correo, telefono);
        this.seguroMedico = seguroMedico;
        this.historialCitas = new ArrayList<>();
    }

    public String getSeguroMedico() {
        return seguroMedico;
    }

    public List<Cita> getHistorialCitas() {
        return historialCitas;
    }

    public Cita agendarCita(String fecha, String hora, Medico medico) {
        Cita nuevaCita = new Cita(fecha, hora, this, medico);
        historialCitas.add(nuevaCita);
        medico.recibirCita(nuevaCita);
        System.out.println(getNombre() + " agendo una cita con Dr(a). " + medico.getNombre());
        return nuevaCita;
    }

    public void cancelarCita(Cita cita) {
        cita.cancelar();
    }

    // Polimorfismo: sobrescritura del método de Persona
    @Override
    public void mostrarDatos() {
        System.out.println("[PACIENTE] Nombre: " + getNombre() + " | DNI: " + getDni()
                + " | Seguro: " + seguroMedico + " | Citas registradas: " + historialCitas.size());
    }
}