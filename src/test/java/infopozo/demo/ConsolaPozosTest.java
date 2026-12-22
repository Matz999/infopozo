package infopozo.demo;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

class ConsolaPozosTest {

    private String sesion(String... lineas) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream salida = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        String entrada = lineas.length == 0 ? "" : String.join("\n", lineas) + "\n";
        new ConsolaPozos(new Scanner(entrada), salida).ejecutar();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void daLaBienvenidaYMuestraElMenu() {
        String salida = sesion("0");
        assertTrue(salida.contains("Bienvenido"));
        assertTrue(salida.contains("1. Crear un pozo"));
        assertTrue(salida.contains("¡Hasta luego!"));
    }

    @Test
    void muestraLaAyudaDeComandos() {
        String salida = sesion("5", "0");
        assertTrue(salida.contains("o   abrir"));
        assertTrue(salida.contains("r   restablecer"));
    }

    @Test
    void creaUnPozoConNombreYLeEnviaComandos() {
        String salida = sesion("1", "norte", "200", "3", "o++pp", "", "0");
        assertTrue(salida.contains("Pozo 'norte' creado"));
        assertTrue(salida.contains("condición = PRODUCIENDO | choke = 30% | acumulada = 120 m3"));
    }

    @Test
    void losPozosSonIndependientes() {
        String salida = sesion(
                "1", "norte", "200",
                "1", "sur", "100",
                "2", "norte", "3", "o+p", "",
                "2", "2", "3", "",
                "0");
        assertTrue(salida.contains("condición = PRODUCIENDO | choke = 20% | acumulada = 40 m3"));
        assertTrue(salida.contains("Pozo activo: sur"));
        assertTrue(salida.contains("condición = CERRADO | choke = 0% | acumulada = 0 m3"));
    }

    @Test
    void listaLosPozosMarcandoElActivo() {
        String salida = sesion("1", "norte", "200", "1", "sur", "100", "4", "0");
        assertTrue(salida.contains("norte"));
        assertTrue(salida.contains("* 2.  sur"));
    }

    @Test
    void rechazaNombresRepetidosOVacios() {
        assertTrue(sesion("1", "norte", "200", "1", "norte", "0").contains("ya existe un pozo llamado 'norte'"));
        assertTrue(sesion("1", "", "0").contains("el nombre no puede estar vacío"));
    }

    @Test
    void vuelveAPedirLaProduccionSiNoEsValida() {
        String salida = sesion("1", "norte", "abc", "0", "200", "0");
        assertTrue(salida.contains("'abc' no es un número"));
        assertTrue(salida.contains("La producción normal debe ser mayor que cero"));
        assertTrue(salida.contains("Pozo 'norte' creado"));
    }

    @Test
    void informaElErrorYConservaLosEfectosPrevios() {
        String salida = sesion("1", "norte", "200", "3", "o+p?c", "", "0");
        assertTrue(salida.contains("ERROR: Comando desconocido: '?'"));
        assertTrue(salida.contains("condición = PRODUCIENDO | choke = 20% | acumulada = 40 m3"));
    }

    @Test
    void avisaSiNoHayPozos() {
        assertTrue(sesion("3", "0").contains("todavía no hay pozos"));
        assertTrue(sesion("2", "0").contains("todavía no hay pozos"));
    }

    @Test
    void avisaSiElPozoElegidoNoExiste() {
        assertTrue(sesion("1", "norte", "200", "2", "7", "0").contains("no hay ningún pozo '7'"));
    }

    @Test
    void avisaSiLaOpcionNoExiste() {
        assertTrue(sesion("9", "0").contains("'9' no es una opción del menú"));
    }

    @Test
    void terminaSinErroresSiSeAcabaLaEntrada() {
        assertTrue(sesion().contains("¡Hasta luego!"));
        assertTrue(sesion("1", "norte").contains("¡Hasta luego!"));
    }
}
