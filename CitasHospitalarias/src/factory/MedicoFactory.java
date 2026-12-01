package factory;

import modelo.Medico;

public class MedicoFactory implements PersonaFactory {
    @Override
    public Medico crear(String nombre, String dni, String correo, String telefono, String especialidad) {
        return new Medico(nombre, dni, correo, telefono, especialidad);
    }
}