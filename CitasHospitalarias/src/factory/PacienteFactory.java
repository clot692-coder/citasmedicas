package factory;

import modelo.Paciente;

public class PacienteFactory implements PersonaFactory {
    @Override
    public Paciente crear(String nombre, String dni, String correo, String telefono, String seguro) {
        return new Paciente(nombre, dni, correo, telefono, seguro);
    }
}