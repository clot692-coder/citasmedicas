public abstract class Persona {
    private String nombre;
    private String dni;
    private String correo;
    private String telefono;

    public Persona(String nombre, String dni, String correo, String telefono) {
        this.nombre = nombre;
        this.dni = dni;
        this.correo = correo;
        this.telefono = telefono;
    }

    // Getters y setters (encapsulamiento)
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDni() {
        return dni;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void actualizarContacto(String nuevoCorreo, String nuevoTelefono) {
        this.correo = nuevoCorreo;
        this.telefono = nuevoTelefono;
        System.out.println("Datos de contacto actualizados para " + nombre);
    }

    // Método que será sobrescrito (polimorfismo)
    public void mostrarDatos() {
        System.out.println("Nombre: " + nombre + " | DNI: " + dni + " | Correo: " + correo);
    }
}