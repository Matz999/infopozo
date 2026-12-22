package infopozo;

public class AperturaDeChokeFueraDeRangoException extends PozoException {

    private final int aperturaSolicitada;

    AperturaDeChokeFueraDeRangoException(int aperturaSolicitada) {
        super("Mientras el pozo produce, la apertura del choke debe estar entre "
                + Choke.APERTURA_MINIMA_EN_PRODUCCION + "% y " + Choke.APERTURA_MAXIMA
                + "%, pero se solicito " + aperturaSolicitada + "%");
        this.aperturaSolicitada = aperturaSolicitada;
    }

    public int aperturaSolicitada() {
        return aperturaSolicitada;
    }
}
