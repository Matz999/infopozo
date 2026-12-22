package infopozo;

import static org.junit.jupiter.api.Assertions.*;
import static infopozo.CondicionOperativa.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PozoTest {

    @Nested
    @DisplayName("Creación")
    class Creacion {

        @Test
        void unPozoNuevoEstaCerradoConElChokeEnCeroYSinProduccion() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            assertPozo(pozo, CERRADO, 0, "0");
        }

        @Test
        void recuerdaSuProduccionNormal() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            assertEquals(new BigDecimal("200"), pozo.produccionNormal());
        }

        @ParameterizedTest(name = "producción normal {0}")
        @ValueSource(strings = {"0", "-1", "-200.5"})
        void noSePuedeCrearConProduccionNormalMenorOIgualACero(String produccionNormal) {
            try {
                pozoConProduccionNormalDe(produccionNormal);
                fail("Debería haber lanzado ProduccionNormalInvalidaException");
            } catch (ProduccionNormalInvalidaException error) {
                assertEquals(new BigDecimal(produccionNormal), error.produccionNormal());
            }
        }

        @Test
        void noSePuedeCrearSinProduccionNormal() {
            try {
                Pozo.conProduccionNormalDe(null);
                fail("Debería haber lanzado NullPointerException");
            } catch (NullPointerException error) {
            }
        }
    }

    @Nested
    @DisplayName("Ejemplos del enunciado")
    class EjemplosDelEnunciado {

        @Test
        void ejemploA_produccionNormal() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("o++pp");

            assertPozo(pozo, PRODUCIENDO, 30, "120");
        }

        @Test
        void ejemploB_cambioDeAperturaYCierre() {
            Pozo pozo = pozoConProduccionNormalDe("300");

            pozo.procesar("o+p-pc");

            assertPozo(pozo, CERRADO, 0, "90");
        }

        @Test
        void ejemploC_detencionAnteUnComandoDesconocido() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            try {
                pozo.procesar("o+p?c");
                fail("Debería haber lanzado ComandoDesconocidoException");
            } catch (ComandoDesconocidoException error) {
                assertEquals('?', error.comando());
            }

            assertPozo(pozo, PRODUCIENDO, 20, "40");
        }

        @Test
        void ejemploD_operacionNoPermitida() {
            Pozo pozo = pozoConProduccionNormalDe("100");

            try {
                pozo.procesar("o+ap+r");
                fail("Debería haber lanzado ComandoNoPermitidoException");
            } catch (ComandoNoPermitidoException error) {
                assertEquals("producir", error.operacion());
                assertEquals(EN_EMERGENCIA, error.condicion());
            }

            assertPozo(pozo, EN_EMERGENCIA, 0, "0");
        }
    }

    @Nested
    @DisplayName("Comandos permitidos")
    class ComandosPermitidos {

        @Test
        void abrirPoneElPozoEnProduccionConElChokeAlDiezPorCiento() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("o");

            assertPozo(pozo, PRODUCIENDO, 10, "0");
        }

        @Test
        void aumentarSubeLaAperturaDiezPuntos() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("o+");

            assertPozo(pozo, PRODUCIENDO, 20, "0");
        }

        @Test
        void disminuirBajaLaAperturaDiezPuntos() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("o++-");

            assertPozo(pozo, PRODUCIENDO, 20, "0");
        }

        @Test
        void producirAcumulaLaProduccionDelPeriodoSegunLaApertura() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("o++p");

            assertPozo(pozo, PRODUCIENDO, 30, "60");
        }

        @Test
        void laProduccionDelPeriodoPuedeNoSerEntera() {
            Pozo pozo = pozoConProduccionNormalDe("15");

            pozo.procesar("op");

            assertPozo(pozo, PRODUCIENDO, 10, "1.5");
        }

        @Test
        void laProduccionNormalPuedeTenerDecimales() {
            Pozo pozo = pozoConProduccionNormalDe("123.45");

            pozo.procesar("o++p");

            assertPozo(pozo, PRODUCIENDO, 30, "37.035");
        }

        @Test
        void cerrarDejaElChokeEnCeroYConservaLaProduccion() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("o+pc");

            assertPozo(pozo, CERRADO, 0, "40");
        }

        @Test
        void unPozoCerradoPuedeVolverAAbrirseYSigueAcumulando() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("o+pcop");

            assertPozo(pozo, PRODUCIENDO, 10, "60");
        }

        @Test
        void laAlarmaLlevaAEmergenciaCierraElChokeYConservaLaProduccion() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("o++pa");

            assertPozo(pozo, EN_EMERGENCIA, 0, "60");
        }

        @Test
        void restablecerDejaElPozoCerrado() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("o+par");

            assertPozo(pozo, CERRADO, 0, "40");
        }

        @Test
        void trasRestablecerSePuedeVolverAAbrir() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("oparop");

            assertPozo(pozo, PRODUCIENDO, 10, "40");
        }

        @Test
        void unPaqueteVacioNoCambiaNada() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("");

            assertPozo(pozo, CERRADO, 0, "0");
        }

        @Test
        void elEstadoSeConservaEntrePaquetes() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("o+");
            pozo.procesar("pp");

            assertPozo(pozo, PRODUCIENDO, 20, "80");
        }
    }

    @Nested
    @DisplayName("Límites del choke")
    class LimitesDelChoke {

        @Test
        void sePuedeLlegarAlCienPorCiento() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            pozo.procesar("o+++++++++p");

            assertPozo(pozo, PRODUCIENDO, 100, "200");
        }

        @Test
        void noSePuedeSuperarElCienPorCientoYElChokeQuedaComoEstaba() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            try {
                pozo.procesar("o+++++++++" + "+p");
                fail("Debería haber lanzado AperturaDeChokeFueraDeRangoException");
            } catch (AperturaDeChokeFueraDeRangoException error) {
                assertEquals(110, error.aperturaSolicitada());
            }

            assertPozo(pozo, PRODUCIENDO, 100, "0");
        }

        @Test
        void noSePuedeBajarDelDiezPorCientoMientrasProduceYElChokeQuedaComoEstaba() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            try {
                pozo.procesar("op-p");
                fail("Debería haber lanzado AperturaDeChokeFueraDeRangoException");
            } catch (AperturaDeChokeFueraDeRangoException error) {
                assertEquals(0, error.aperturaSolicitada());
            }

            assertPozo(pozo, PRODUCIENDO, 10, "20");
        }
    }

    @Nested
    @DisplayName("Comandos no permitidos según el estado")
    class ComandosNoPermitidos {

        @ParameterizedTest(name = "''{0}'' con el pozo cerrado")
        @ValueSource(chars = {'c', '+', '-', 'p', 'a', 'r'})
        void conElPozoCerradoSoloSePuedeAbrir(char comando) {
            Pozo pozo = pozoConProduccionNormalDe("200");

            try {
                pozo.procesar(comando + "o");
                fail("Debería haber lanzado ComandoNoPermitidoException");
            } catch (ComandoNoPermitidoException error) {
                assertEquals(CERRADO, error.condicion());
            }

            assertPozo(pozo, CERRADO, 0, "0");
        }

        @ParameterizedTest(name = "''{0}'' con el pozo produciendo")
        @ValueSource(chars = {'o', 'r'})
        void conElPozoProduciendoNoSePuedeAbrirNiRestablecer(char comando) {
            Pozo pozo = pozoConProduccionNormalDe("200");
            pozo.procesar("o+p");

            try {
                pozo.procesar(comando + "p");
                fail("Debería haber lanzado ComandoNoPermitidoException");
            } catch (ComandoNoPermitidoException error) {
                assertEquals(PRODUCIENDO, error.condicion());
            }

            assertPozo(pozo, PRODUCIENDO, 20, "40");
        }

        @ParameterizedTest(name = "''{0}'' con el pozo en emergencia")
        @ValueSource(chars = {'o', 'c', '+', '-', 'p', 'a'})
        void conElPozoEnEmergenciaSoloSePuedeRestablecer(char comando) {
            Pozo pozo = pozoConProduccionNormalDe("200");
            pozo.procesar("o+pa");

            try {
                pozo.procesar(comando + "r");
                fail("Debería haber lanzado ComandoNoPermitidoException");
            } catch (ComandoNoPermitidoException error) {
                assertEquals(EN_EMERGENCIA, error.condicion());
            }

            assertPozo(pozo, EN_EMERGENCIA, 0, "40");
        }

        @Test
        void elMensajeIndicaLaOperacionYLaCondicion() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            try {
                pozo.procesar("p");
                fail("Debería haber lanzado ComandoNoPermitidoException");
            } catch (ComandoNoPermitidoException error) {
                assertEquals("No se puede producir con el pozo en condición CERRADO", error.getMessage());
            }
        }
    }

    @Nested
    @DisplayName("Comandos desconocidos")
    class ComandosDesconocidos {

        @ParameterizedTest(name = "''{0}''")
        @ValueSource(chars = {'?', 'x', 'O', 'P', ' ', '\u2212'})
        void cualquierOtroCaracterEsUnComandoDesconocidoYDetieneElProcesamiento(char comando) {
            Pozo pozo = pozoConProduccionNormalDe("200");

            try {
                pozo.procesar("op" + comando + "p");
                fail("Debería haber lanzado ComandoDesconocidoException");
            } catch (ComandoDesconocidoException error) {
                assertEquals(comando, error.comando());
            }

            assertPozo(pozo, PRODUCIENDO, 10, "20");
        }

        @Test
        void noSePuedeProcesarUnPaqueteNulo() {
            Pozo pozo = pozoConProduccionNormalDe("200");

            try {
                pozo.procesar(null);
                fail("Debería haber lanzado NullPointerException");
            } catch (NullPointerException error) {
            }

            assertPozo(pozo, CERRADO, 0, "0");
        }
    }

    private static Pozo pozoConProduccionNormalDe(String produccionNormal) {
        return Pozo.conProduccionNormalDe(new BigDecimal(produccionNormal));
    }

    private static void assertPozo(Pozo pozo, CondicionOperativa condicion, int aperturaDelChoke,
                                   String produccionAcumulada) {
        assertEquals(condicion, pozo.condicionOperativa(), "condición operativa");
        assertEquals(aperturaDelChoke, pozo.aperturaDelChoke(), "apertura del choke");
        BigDecimal esperada = new BigDecimal(produccionAcumulada);
        assertEquals(0, esperada.compareTo(pozo.produccionAcumulada()),
                "producción acumulada: esperada " + esperada + " pero fue " + pozo.produccionAcumulada());
    }
}
