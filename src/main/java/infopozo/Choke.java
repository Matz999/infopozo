package infopozo;

import java.math.BigDecimal;

/** Inmutable: cada ajuste devuelve un choke nuevo, así un ajuste inválido falla sin modificar nada. */
final class Choke {

    static final int PASO = 10;
    static final int APERTURA_MINIMA_EN_PRODUCCION = 10;
    static final int APERTURA_MAXIMA = 100;

    static final Choke CERRADO = new Choke(0);
    static final Choke APERTURA_INICIAL = new Choke(APERTURA_MINIMA_EN_PRODUCCION);

    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    private final int apertura;

    private Choke(int apertura) {
        this.apertura = apertura;
    }

    Choke aumentado() {
        int aperturaSolicitada = apertura + PASO;
        if (aperturaSolicitada > APERTURA_MAXIMA) {
            throw new AperturaDeChokeFueraDeRangoException(aperturaSolicitada);
        }
        return new Choke(aperturaSolicitada);
    }

    Choke disminuido() {
        int aperturaSolicitada = apertura - PASO;
        if (aperturaSolicitada < APERTURA_MINIMA_EN_PRODUCCION) {
            throw new AperturaDeChokeFueraDeRangoException(aperturaSolicitada);
        }
        return new Choke(aperturaSolicitada);
    }

    BigDecimal produccionDelPeriodo(BigDecimal produccionNormal) {
        return produccionNormal.multiply(BigDecimal.valueOf(apertura)).divide(CIEN);
    }

    int apertura() {
        return apertura;
    }
}
