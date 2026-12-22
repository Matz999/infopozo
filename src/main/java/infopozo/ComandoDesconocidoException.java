package infopozo;

public class ComandoDesconocidoException extends PozoException {

    private final char comando;

    ComandoDesconocidoException(char comando) {
        super("Comando desconocido: '" + comando + "'");
        this.comando = comando;
    }

    public char comando() {
        return comando;
    }
}
