package infopozo;

final class PozoCerrado extends EstadoPozo {

    @Override
    CondicionOperativa condicion() {
        return CondicionOperativa.CERRADO;
    }

    @Override
    boolean permiteAbrir() {
        return true;
    }
}
