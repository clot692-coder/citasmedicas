package factory;

import modelo.Persona;

public interface PersonaFactory {
    Persona crear(String nombre, String dni, String correo, String telefono, String extra);
}