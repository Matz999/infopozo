package infopozo;

final class PozoProduciendo extends EstadoPozo {

    @Override
    CondicionOperativa condicion() {
        return CondicionOperativa.PRODUCIENDO;
    }

    @Override
    boolean permiteCerrar() {
        return true;
    }

    @Override
    boolean permiteAumentarApertura() {
        return true;
    }

    @Override
    boolean permiteDisminuirApertura() {
        return true;
    }

    @Override
    boolean permiteProducir() {
        return true;
    }

    @Override
    boolean permiteActivarAlarma() {
        return true;
    }
}
