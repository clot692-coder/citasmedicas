package factory;

import modelo.Administrador;

public class AdministradorFactory implements PersonaFactory {
    @Override
    public Administrador crear(String nombre, String dni, String correo, String telefono, String nivel) {
        return new Administrador(nombre, dni, correo, telefono, nivel);
    }
}