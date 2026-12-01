import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Clase encargada de registrar pacientes "desde cero" (por consola)
 * y mantener la lista de pacientes registrados en el sistema.
 *
 * Se puede usar de dos formas:
 *  1) Llamando a registrarPaciente(Scanner) desde tu Main.java
 *  2) Ejecutando esta clase directamente (tiene su propio main con menú)
 */
public class RegistroPacientes {

    private List<Paciente> pacientes;

    public RegistroPacientes() {
        this.pacientes = new ArrayList<>();
    }

    public List<Paciente> getPacientes() {
        return pacientes;
    }

    // Pide los datos por consola y crea un nuevo Paciente
    public Paciente registrarPaciente(Scanner sc) {
        System.out.println("\n--- Registro de nuevo paciente ---");

        String nombre = pedirTextoNoVacio(sc, "Nombre completo: ");
        String dni = pedirDniValido(sc);
        String correo = pedirCorreoValido(sc);
        String telefono = pedirTelefonoValido(sc);

        System.out.print("Seguro medico (o 'Ninguno'): ");
        String seguroMedico = sc.nextLine().trim();
        if (seguroMedico.isEmpty()) {
            seguroMedico = "Ninguno";
        }

        Paciente nuevoPaciente = new Paciente(nombre, dni, correo, telefono, seguroMedico);
        pacientes.add(nuevoPaciente);

        System.out.println("Paciente registrado con exito:");
        nuevoPaciente.mostrarDatos();

        return nuevoPaciente;
    }

    // Pide un texto y no deja continuar si viene vacio
    private String pedirTextoNoVacio(Scanner sc, String mensaje) {
        String texto;
        while (true) {
            System.out.print(mensaje);
            texto = sc.nextLine().trim();
            if (texto.isEmpty()) {
                System.out.println("Este campo no puede estar vacio.");
                continue;
            }
            break;
        }
        return texto;
    }

    // Valida que el DNI tenga 8 digitos numericos y no este repetido
    private String pedirDniValido(Scanner sc) {
        String dni;
        while (true) {
            System.out.print("DNI (8 digitos): ");
            dni = sc.nextLine().trim();

            if (!dni.matches("\\d{8}")) {
                System.out.println("DNI invalido, debe tener 8 digitos numericos.");
                continue;
            }
            if (existeDni(dni)) {
                System.out.println("Ya existe un paciente registrado con ese DNI.");
                continue;
            }
            break;
        }
        return dni;
    }

    // Valida un formato basico de correo (algo@algo.algo)
    private String pedirCorreoValido(Scanner sc) {
        String correo;
        while (true) {
            System.out.print("Correo: ");
            correo = sc.nextLine().trim();
            if (!correo.matches("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$")) {
                System.out.println("Correo invalido, usa el formato ejemplo@correo.com");
                continue;
            }
            break;
        }
        return correo;
    }

    // Valida que el telefono tenga 9 digitos numericos (formato Peru)
    private String pedirTelefonoValido(Scanner sc) {
        String telefono;
        while (true) {
            System.out.print("Telefono (9 digitos): ");
            telefono = sc.nextLine().trim();
            if (!telefono.matches("\\d{9}")) {
                System.out.println("Telefono invalido, debe tener 9 digitos numericos.");
                continue;
            }
            break;
        }
        return telefono;
    }

    private boolean existeDni(String dni) {
        return buscarPorDni(dni) != null;
    }

    // Busca un paciente por DNI, o devuelve null si no existe
    private Paciente buscarPorDni(String dni) {
        for (Paciente p : pacientes) {
            if (p.getDni().equals(dni)) {
                return p;
            }
        }
        return null;
    }

    public void listarPacientes() {
        System.out.println("\n--- Lista de pacientes registrados ---");
        if (pacientes.isEmpty()) {
            System.out.println("No hay pacientes registrados todavia.");
            return;
        }
        for (Paciente p : pacientes) {
            p.mostrarDatos();
        }
    }

    // Busca y muestra un paciente por DNI
    public void buscarPaciente(Scanner sc) {
        System.out.print("\nDNI a buscar: ");
        String dni = sc.nextLine().trim();
        Paciente encontrado = buscarPorDni(dni);

        if (encontrado == null) {
            System.out.println("No se encontro ningun paciente con ese DNI.");
        } else {
            System.out.println("Paciente encontrado:");
            encontrado.mostrarDatos();
        }
    }

    // Elimina un paciente por DNI, con confirmacion
    public void eliminarPaciente(Scanner sc) {
        System.out.print("\nDNI del paciente a eliminar: ");
        String dni = sc.nextLine().trim();
        Paciente encontrado = buscarPorDni(dni);

        if (encontrado == null) {
            System.out.println("No se encontro ningun paciente con ese DNI.");
            return;
        }

        System.out.print("Seguro que deseas eliminar a " + encontrado.getNombre() + "? (S/N): ");
        String confirmacion = sc.nextLine().trim();
        if (confirmacion.equalsIgnoreCase("S")) {
            pacientes.remove(encontrado);
            System.out.println("Paciente eliminado correctamente.");
        } else {
            System.out.println("Operacion cancelada.");
        }
    }

    // Menu de consola independiente para probar el registro
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        RegistroPacientes registro = new RegistroPacientes();
        int opcion;

        do {
            System.out.println("\n=== Menu Registro de Pacientes ===");
            System.out.println("1. Registrar nuevo paciente");
            System.out.println("2. Listar pacientes registrados");
            System.out.println("3. Buscar paciente por DNI");
            System.out.println("4. Eliminar paciente por DNI");
            System.out.println("0. Salir");
            System.out.print("Elige una opcion: ");

            opcion = leerOpcion(sc);

            switch (opcion) {
                case 1:
                    registro.registrarPaciente(sc);
                    break;
                case 2:
                    registro.listarPacientes();
                    break;
                case 3:
                    registro.buscarPaciente(sc);
                    break;
                case 4:
                    registro.eliminarPaciente(sc);
                    break;
                case 0:
                    System.out.println("Saliendo...");
                    break;
                default:
                    System.out.println("Opcion invalida.");
            }
        } while (opcion != 0);

        sc.close();
    }

    // Lee la opcion del menu sin romper el programa si no es un numero
    private static int leerOpcion(Scanner sc) {
        String entrada = sc.nextLine().trim();
        try {
            return Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            return -1; // cae en "Opcion invalida" del switch
        }
    }
}