package controlador;

import modelo.Persona;
import repositorio.ClinicaRepositorio;
import vista.ConsolaVista;
import java.util.stream.Collectors;

public class PrincipalController {
    private final ConsolaVista vista;
    private final PacienteController pacientes;
    private final CitaController citas;

    public PrincipalController(ConsolaVista vista) {
        this.vista = vista;
        this.pacientes = new PacienteController(vista);
        this.citas = new CitaController(vista);
    }

    public void iniciar() {
        int opcion;
        do {
            vista.menuPrincipal();
            opcion = vista.leerEntero("Elige una opcion: ");
            switch (opcion) {
                case 1: pacientes.ejecutarMenu(); break;
                case 2: citas.ejecutarMenu(); break;
                case 3:
                    vista.mostrarLista("Personas del sistema",
                            ClinicaRepositorio.getInstancia().getTodasLasPersonas().stream()
                                    .map(Persona::descripcion).collect(Collectors.toList()));
                    break;
                case 0: vista.mostrar("Hasta luego."); break;
                default: vista.mostrarError("Opcion invalida.");
            }
        } while (opcion != 0);
    }
}