package validacion;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public final class Validadores {
    private Validadores() { }

    public static final Validador CUALQUIERA = new ValidadorSimple(t -> true, "");
    public static final Validador NO_VACIO = new ValidadorSimple(
            t -> !t.isEmpty(), "Este campo no puede estar vacio.");
    public static final Validador NOMBRE = new ValidadorDetalle(Validadores::chequearNombre);
    public static final Validador DNI = new ValidadorDetalle(Validadores::chequearDni);
    public static final Validador CORREO = new ValidadorDetalle(Validadores::chequearCorreo);
    public static final Validador TELEFONO = new ValidadorDetalle(Validadores::chequearTelefono);
    public static final Validador FECHA_FUTURA = new ValidadorDetalle(Validadores::chequearFecha);
    public static final Validador HORA = new ValidadorDetalle(Validadores::chequearHora);

    private static String digitos(int n) {
        return n == 1 ? "1 digito" : n + " digitos";
    }

    static String chequearNombre(String t) {
        if (t.isEmpty()) return "El nombre es obligatorio.";
        if (t.matches(".*\\d.*")) return "El nombre no debe tener numeros.";
        if (!t.matches("[\\p{L} .'-]+")) return "El nombre solo debe tener letras y espacios.";
        if (t.length() < 3) return "El nombre es muy corto (minimo 3 letras, tienes " + t.length() + ").";
        if (t.length() > 60) return "El nombre es muy largo (maximo 60 letras, tienes " + t.length() + ").";
        return null;
    }

    static String chequearDni(String t) {
        if (t.isEmpty()) return "El DNI es obligatorio.";
        if (!t.matches("\\d+")) return "El DNI solo debe tener numeros (sin letras, espacios ni simbolos).";
        int n = t.length();
        if (n < 8) {
            int f = 8 - n;
            return "Al DNI le " + (f == 1 ? "falta " : "faltan ") + digitos(f) + " (tienes " + n + " de 8).";
        }
        if (n > 8) {
            return "El DNI tiene " + digitos(n - 8) + " de mas (tienes " + n + ", deben ser 8).";
        }
        return null;
    }

    static String chequearTelefono(String t) {
        if (t.isEmpty()) return "El numero de celular es obligatorio.";
        if (!t.matches("\\d+")) return "El celular solo debe tener numeros (sin espacios ni guiones).";
        if (t.charAt(0) != '9') return "El celular debe empezar con 9.";
        int n = t.length();
        if (n < 9) {
            int f = 9 - n;
            return "Al celular le " + (f == 1 ? "falta " : "faltan ") + digitos(f) + " (tienes " + n + " de 9).";
        }
        if (n > 9) {
            return "El celular tiene " + digitos(n - 9) + " de mas (tienes " + n + ", deben ser 9).";
        }
        return null;
    }

    static String chequearCorreo(String t) {
        if (t.isEmpty()) return "El correo es obligatorio.";
        if (t.matches(".*\\s.*")) return "El correo no debe tener espacios.";
        long arrobas = t.chars().filter(c -> c == '@').count();
        if (arrobas == 0) return "Falta el simbolo @ (ejemplo: nombre@gmail.com).";
        if (arrobas > 1) return "El correo tiene mas de un @.";
        int pos = t.indexOf('@');
        String usuario = t.substring(0, pos);
        String dominio = t.substring(pos + 1);
        if (usuario.isEmpty()) return "Falta el nombre de usuario antes del @.";
        if (dominio.isEmpty()) return "Falta el dominio despues del @ (ejemplo: gmail.com).";
        if (!dominio.contains(".")) return "Falta el punto y la terminacion del dominio (ejemplo: .com o .pe).";
        if (dominio.startsWith(".") || dominio.contains("..")) return "El dominio es incorrecto, revisa los puntos.";
        if (dominio.endsWith(".")) return "Falta la terminacion despues del punto (ejemplo: .com o .pe).";
        String terminacion = dominio.substring(dominio.lastIndexOf('.') + 1);
        if (terminacion.length() < 2) return "La terminacion del dominio es muy corta (ejemplo: .com, .pe).";
        if (!t.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)*\\.[a-zA-Z]{2,}$")) {
            return "El correo tiene caracteres no permitidos.";
        }
        return null;
    }

    static String chequearFecha(String t) {
        if (t.isEmpty()) return "La fecha es obligatoria (formato AAAA-MM-DD).";
        try {
            if (LocalDate.parse(t).isBefore(LocalDate.now())) {
                return "Esa fecha ya paso. Elige hoy o una fecha futura.";
            }
            return null;
        } catch (DateTimeParseException e) {
            return "Fecha incorrecta. Usa el formato AAAA-MM-DD (ejemplo: 2026-11-05).";
        }
    }

    static String chequearHora(String t) {
        if (t.isEmpty()) return "La hora es obligatoria (formato HH:mm).";
        try {
            LocalTime.parse(t);
            return null;
        } catch (DateTimeParseException e) {
            return "Hora incorrecta. Usa el formato HH:mm con dos digitos (ejemplo: 09:30).";
        }
    }
}