package validacion;

public interface Validador {
    boolean esValido(String texto);

    String mensajeError();

    default String mensajeError(String texto) {
        return mensajeError();
    }
}