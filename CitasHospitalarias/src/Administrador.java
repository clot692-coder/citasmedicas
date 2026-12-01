public class Administrador extends Persona {
    private String nivelAcceso;

    public Administrador(String nombre, String dni, String correo, String telefono, String nivelAcceso) {
        super(nombre, dni, correo, telefono);
        this.nivelAcceso = nivelAcceso;
    }

    public String getNivelAcceso() {
        return nivelAcceso;
    }

    public void gestionarUsuarios() {
        System.out.println("Administrador " + getNombre() + " esta gestionando usuarios del sistema.");
    }

    public void generarReporte() {
        System.out.println("Generando reporte general de citas...");
    }

    // Polimorfismo: sobrescritura del método de Persona
    @Override
    public void mostrarDatos() {
        System.out.println("[ADMIN] Nombre: " + getNombre() + " | DNI: " + getDni()
                + " | Nivel de acceso: " + nivelAcceso);
    }
}