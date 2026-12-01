package modelo;

public class Administrador extends Persona {
    private final String nivelAcceso;

    public Administrador(String nombre, String dni, String correo, String telefono, String nivelAcceso) {
        super(nombre, dni, correo, telefono);
        this.nivelAcceso = nivelAcceso;
    }

    public String getNivelAcceso() { return nivelAcceso; }

    @Override
    public String getRol() { return "ADMIN"; }

    @Override
    public String descripcion() {
        return super.descripcion() + " | Nivel de acceso: " + nivelAcceso;
    }
}