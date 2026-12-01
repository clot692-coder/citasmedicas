package controlador;

import factory.PacienteFactory;
import modelo.Cita;
import modelo.EstadoCita;
import modelo.Paciente;
import repositorio.ClinicaRepositorio;
import validacion.Validadores;
import vista.ConsolaVista;
import java.util.Optional;
import java.util.stream.Collectors;

public class PacienteController {
    private final ClinicaRepositorio repo = ClinicaRepositorio.getInstancia();
    private final PacienteFactory factory = new PacienteFactory();
    private final ConsolaVista vista;

    public PacienteController(ConsolaVista vista) {
        this.vista = vista;
    }

    public void ejecutarMenu() {
        int opcion;
        do {
            vista.menuPacientes();
            opcion = vista.leerEntero("Elige una opcion: ");
            switch (opcion) {
                case 1: registrarPacientes(); break;
                case 2: listar(); break;
                case 3: buscar(); break;
                case 4: actualizarContacto(); break;
                case 5: eliminar(); break;
                case 0: break;
                default: vista.mostrarError("Opcion invalida.");
            }
        } while (opcion != 0);
    }

    private void registrarPacientes() {
        do {
            registrarUno();
        } while (vista.confirmar("\nRegistrar otro paciente?"));
    }

    private void registrarUno() {
        vista.mostrarTitulo("Registro de nuevo paciente");
        String nombre = vista.leerTexto("Nombre completo: ", Validadores.NOMBRE);
        String dni = pedirDniNoRepetido();
        String correo = vista.leerTexto("Correo: ", Validadores.CORREO);
        String telefono = vista.leerTexto("Telefono (9 digitos): ", Validadores.TELEFONO);
        String seguro = vista.leerTexto("Seguro medico (Enter = Ninguno): ", Validadores.CUALQUIERA);
        if (seguro.isEmpty()) {
            seguro = "Ninguno";
        }

        Paciente nuevo = factory.crear(nombre, dni, correo, telefono, seguro);

        vista.mostrar("\nResumen a registrar:\n" + nuevo.descripcion());
        if (vista.confirmar("Confirmas el registro?")) {
            repo.agregarPaciente(nuevo);
            vista.mostrarExito("Paciente registrado correctamente.");
        } else {
            vista.mostrar("Registro cancelado.");
        }
    }

    private String pedirDniNoRepetido() {
        while (true) {
            String dni = vista.leerTexto("DNI (8 digitos): ", Validadores.DNI);
            if (repo.buscarPacientePorDni(dni).isPresent()) {
                vista.mostrarError("Ya existe un paciente con ese DNI.");
            } else {
                return dni;
            }
        }
    }

    private void listar() {
        vista.mostrarLista("Pacientes registrados",
                repo.getPacientes().stream().map(Paciente::descripcion).collect(Collectors.toList()));
    }

    private void buscar() {
        String dni = vista.leerTexto("DNI a buscar: ", Validadores.DNI);
        Optional<Paciente> p = repo.buscarPacientePorDni(dni);
        if (p.isPresent()) {
            vista.mostrar(p.get().descripcion());
        } else {
            vista.mostrarError("No se encontro ningun paciente con ese DNI.");
        }
    }

    private void actualizarContacto() {
        String dni = vista.leerTexto("DNI del paciente: ", Validadores.DNI);
        Optional<Paciente> p = repo.buscarPacientePorDni(dni);
        if (!p.isPresent()) {
            vista.mostrarError("No se encontro ningun paciente con ese DNI.");
            return;
        }
        String correo = vista.leerTexto("Nuevo correo: ", Validadores.CORREO);
        String telefono = vista.leerTexto("Nuevo telefono: ", Validadores.TELEFONO);
        p.get().actualizarContacto(correo, telefono);
        vista.mostrarExito("Contacto actualizado.");
    }

    private void eliminar() {
        String dni = vista.leerTexto("DNI del paciente a eliminar: ", Validadores.DNI);
        Optional<Paciente> p = repo.buscarPacientePorDni(dni);
        if (!p.isPresent()) {
            vista.mostrarError("No se encontro ningun paciente con ese DNI.");
            return;
        }
        if (vista.confirmar("Seguro que deseas eliminar a " + p.get().getNombre() + "?")) {
            for (Cita c : p.get().getHistorialCitas()) {
                if (c.getEstado() != EstadoCita.CANCELADA) {
                    c.cancelar();
                }
            }
            repo.eliminarPaciente(p.get());
            vista.mostrarExito("Paciente eliminado y sus citas activas fueron canceladas.");
        } else {
            vista.mostrar("Operacion cancelada.");
        }
    }
}