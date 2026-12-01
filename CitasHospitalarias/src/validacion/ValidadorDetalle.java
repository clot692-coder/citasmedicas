package validacion;

import java.util.function.Function;

public class ValidadorDetalle implements Validador {
    private final Function<String, String> regla;

    public ValidadorDetalle(Function<String, String> regla) {
        this.regla = regla;
    }

    @Override
    public boolean esValido(String texto) {
        return regla.apply(texto) == null;
    }

    @Override
    public String mensajeError() {
        return "Dato invalido.";
    }

    @Override
    public String mensajeError(String texto) {
        String mensaje = regla.apply(texto);
        return mensaje == null ? "" : mensaje;
    }
}