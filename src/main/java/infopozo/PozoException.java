package infopozo;

public abstract class PozoException extends RuntimeException {

    protected PozoException(String mensaje) {
        super(mensaje);
    }
}
