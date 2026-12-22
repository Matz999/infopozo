package infopozo;

import java.math.BigDecimal;

public class ProduccionNormalInvalidaException extends PozoException {

    private final BigDecimal produccionNormal;

    ProduccionNormalInvalidaException(BigDecimal produccionNormal) {
        super("La producción normal debe ser mayor que cero, pero fue " + produccionNormal);
        this.produccionNormal = produccionNormal;
    }

    public BigDecimal produccionNormal() {
        return produccionNormal;
    }
}
