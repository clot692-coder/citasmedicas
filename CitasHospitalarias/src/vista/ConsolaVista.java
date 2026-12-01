package vista;

import validacion.Validador;
import java.util.List;
import java.util.Scanner;

public class ConsolaVista {
    private final Scanner sc = new Scanner(System.in);

    public void mostrar(String texto) { System.out.println(texto); }
    public void mostrarTitulo(String t) { System.out.println("\n=== " + t + " ==="); }
    public void mostrarExito(String t) { System.out.println("[OK] " + t); }
    public void mostrarError(String t) { System.out.println("[ERROR] " + t); }

    public void mostrarLista(String titulo, List<String> lineas) {
        mostrarTitulo(titulo);
        if (lineas.isEmpty()) {
            System.out.println("(sin registros)");
            return;
        }
        for (String l : lineas) {
            System.out.println(l);
        }
    }

    public String leerTexto(String mensaje, Validador validador) {
        while (true) {
            System.out.print(mensaje);
            String texto = leerLinea();
            if (validador.esValido(texto)) {
                return texto;
            }
            mostrarError(validador.mensajeError());
        }
    }

    public int leerEntero(String mensaje) {
        System.out.print(mensaje);
        try {
            return Integer.parseInt(leerLinea());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public boolean confirmar(String mensaje) {
        System.out.print(mensaje + " (S/N): ");
        return leerLinea().equalsIgnoreCase("S");
    }

    private String leerLinea() {
        if (!sc.hasNextLine()) {
            System.out.println("\nEntrada finalizada. Cerrando sistema.");
            System.exit(0);
        }
        return sc.nextLine().trim();
    }

    public void menuPrincipal() {
        mostrarTitulo("SISTEMA DE CITAS MEDICAS");
        mostrar("1. Gestion de pacientes");
        mostrar("2. Gestion de citas");
        mostrar("3. Ver todas las personas del sistema");
        mostrar("0. Salir");
    }

    public void menuPacientes() {
        mostrarTitulo("PACIENTES");
        mostrar("1. Registrar nuevo paciente");
        mostrar("2. Listar pacientes");
        mostrar("3. Buscar paciente por DNI");
        mostrar("4. Actualizar contacto");
        mostrar("5. Eliminar paciente");
        mostrar("0. Volver");
    }

    public void menuCitas() {
        mostrarTitulo("CITAS");
        mostrar("1. Agendar cita");
        mostrar("2. Listar citas");
        mostrar("3. Confirmar cita (atencion del medico)");
        mostrar("4. Cancelar cita");
        mostrar("5. Reprogramar cita");
        mostrar("0. Volver");
    }
}