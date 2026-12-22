package infopozo;

public class ComandoNoPermitidoException extends PozoException {

    private final String operacion;
    private final CondicionOperativa condicion;

    ComandoNoPermitidoException(String operacion, CondicionOperativa condicion) {
        super("No se puede " + operacion + " con el pozo en condición " + condicion);
        this.operacion = operacion;
        this.condicion = condicion;
    }

    public String operacion() {
        return operacion;
    }

    public CondicionOperativa condicion() {
        return condicion;
    }
}
