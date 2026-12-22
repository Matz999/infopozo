package infopozo;

/** devuelve que comandos permite cada estado, por defecto ninguno, cada subclase redefine los que acepta. */
abstract class EstadoPozo {

    static final EstadoPozo CERRADO = new PozoCerrado();
    static final EstadoPozo PRODUCIENDO = new PozoProduciendo();
    static final EstadoPozo EN_EMERGENCIA = new PozoEnEmergencia();

    abstract CondicionOperativa condicion();

    boolean permiteAbrir() {
        return false;
    }

    boolean permiteCerrar() {
        return false;
    }

    boolean permiteAumentarApertura() {
        return false;
    }

    boolean permiteDisminuirApertura() {
        return false;
    }

    boolean permiteProducir() {
        return false;
    }

    boolean permiteActivarAlarma() {
        return false;
    }

    boolean permiteRestablecer() {
        return false;
    }
}
