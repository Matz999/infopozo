package infopozo;

final class PozoEnEmergencia extends EstadoPozo {

    @Override
    CondicionOperativa condicion() {
        return CondicionOperativa.EN_EMERGENCIA;
    }

    @Override
    boolean permiteRestablecer() {
        return true;
    }
}
