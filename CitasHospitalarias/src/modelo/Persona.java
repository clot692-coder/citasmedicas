package modelo;

public abstract class Persona {
    private String nombre;
    private final String dni;
    private String correo;
    private String telefono;

    public Persona(String nombre, String dni, String correo, String telefono) {
        this.nombre = nombre;
        this.dni = dni;
        this.correo = correo;
        this.telefono = telefono;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDni() { return dni; }
    public String getCorreo() { return correo; }
    public String getTelefono() { return telefono; }

    public void actualizarContacto(String nuevoCorreo, String nuevoTelefono) {
        this.correo = nuevoCorreo;
        this.telefono = nuevoTelefono;
    }

    public abstract String getRol();

    public String descripcion() {
        return "[" + getRol() + "] " + nombre + " | DNI: " + dni
                + " | Correo: " + correo + " | Tel: " + telefono;
    }
}