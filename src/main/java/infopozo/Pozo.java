package infopozo;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public final class Pozo {

    private static final Map<Character, Consumer<Pozo>> COMANDOS = Map.of(
            'o', Pozo::abrir,
            'c', Pozo::cerrar,
            '+', Pozo::aumentarApertura,
            '-', Pozo::disminuirApertura,
            'p', Pozo::producir,
            'a', Pozo::activarAlarma,
            'r', Pozo::restablecer);

    private final BigDecimal produccionNormal;
    private EstadoPozo estado = EstadoPozo.CERRADO;
    private Choke choke = Choke.CERRADO;
    private BigDecimal produccionAcumulada = BigDecimal.ZERO;

    private Pozo(BigDecimal produccionNormal) {
        this.produccionNormal = produccionNormal;
    }

    public static Pozo conProduccionNormalDe(BigDecimal produccionNormal) {
        Objects.requireNonNull(produccionNormal, "produccionNormal");
        if (produccionNormal.signum() <= 0) {
            throw new ProduccionNormalInvalidaException(produccionNormal);
        }
        return new Pozo(produccionNormal);
    }

    /**
     * procesa string de izquierda a derecha. comando invalido throws
     * {@link PozoException}: ese comando no tiene efecto, los siguientes no se procesan
     *	los anteriores conservan sus efectos.
     */
    public void procesar(String paqueteDeComandos) {
        Objects.requireNonNull(paqueteDeComandos, "paqueteDeComandos");
        for (char comando : paqueteDeComandos.toCharArray()) {
            comandoPara(comando).accept(this);
        }
    }

    public BigDecimal produccionNormal() {
        return produccionNormal;
    }

    public CondicionOperativa condicionOperativa() {
        return estado.condicion();
    }

    public int aperturaDelChoke() {
        return choke.apertura();
    }

    public BigDecimal produccionAcumulada() {
        return produccionAcumulada;
    }

    private static Consumer<Pozo> comandoPara(char comando) {
        Consumer<Pozo> accion = COMANDOS.get(comando);
        if (accion == null) {
            throw new ComandoDesconocidoException(comando);
        }
        return accion;
    }

    private void abrir() {
        verificarPermitido(estado.permiteAbrir(), "abrir");
        estado = EstadoPozo.PRODUCIENDO;
        choke = Choke.APERTURA_INICIAL;
    }

    private void cerrar() {
        verificarPermitido(estado.permiteCerrar(), "cerrar");
        pasarACerrado();
    }

    private void aumentarApertura() {
        verificarPermitido(estado.permiteAumentarApertura(), "aumentar la apertura");
        choke = choke.aumentado(); // si falla, choke conserva su valor anterior
    }

    private void disminuirApertura() {
        verificarPermitido(estado.permiteDisminuirApertura(), "disminuir la apertura");
        choke = choke.disminuido();
    }

    private void producir() {
        verificarPermitido(estado.permiteProducir(), "producir");
        produccionAcumulada = produccionAcumulada.add(choke.produccionDelPeriodo(produccionNormal));
    }

    private void activarAlarma() {
        verificarPermitido(estado.permiteActivarAlarma(), "activar la alarma");
        estado = EstadoPozo.EN_EMERGENCIA;
        choke = Choke.CERRADO;
    }

    private void restablecer() {
        verificarPermitido(estado.permiteRestablecer(), "restablecer");
        pasarACerrado();
    }

    private void pasarACerrado() {
        estado = EstadoPozo.CERRADO;
        choke = Choke.CERRADO;
    }

    private void verificarPermitido(boolean permitido, String operacion) {
        if (!permitido) {
            throw new ComandoNoPermitidoException(operacion, estado.condicion());
        }
    }
}
