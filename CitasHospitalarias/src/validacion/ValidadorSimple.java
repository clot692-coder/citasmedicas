package validacion;

import java.util.function.Predicate;

public class ValidadorSimple implements Validador {
    private final Predicate<String> regla;
    private final String mensaje;

    public ValidadorSimple(Predicate<String> regla, String mensaje) {
        this.regla = regla;
        this.mensaje = mensaje;
    }

    @Override public boolean esValido(String texto) { return regla.test(texto); }
    @Override public String mensajeError() { return mensaje; }
}