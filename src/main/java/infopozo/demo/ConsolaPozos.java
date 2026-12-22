package infopozo.demo;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import infopozo.Pozo;
import infopozo.PozoException;

public final class ConsolaPozos {

    private static final String BIENVENIDA = """
            ==================================================
              Bienvenido al simulador de pozos productores
            ==================================================
            Creá uno o más pozos, elegí cuál está activo y
            enviale comandos para ver cómo responde.
            """;

    private static final String MENU = """

            ¿Qué querés hacer?
              1. Crear un pozo
              2. Elegir el pozo activo
              3. Enviar comandos al pozo activo
              4. Ver todos los pozos
              5. Ver la ayuda de comandos
              0. Salir
            """;

    private static final String AYUDA = """

            Comandos del pozo (se procesan de izquierda a derecha):
              o   abrir             solo si está CERRADO        choke al 10%
              c   cerrar            solo si está PRODUCIENDO    choke al 0%
              +   aumentar choke    solo si está PRODUCIENDO    +10 puntos (máximo 100%)
              -   disminuir choke   solo si está PRODUCIENDO    -10 puntos (mínimo 10%)
              p   producir          solo si está PRODUCIENDO    produccion normal x apertura / 100 (m3)
              a   alarma            solo si está PRODUCIENDO    pasa a EN_EMERGENCIA, choke al 0%
              r   restablecer       solo si está EN_EMERGENCIA  vuelve a CERRADO

            Si un comando falla, los anteriores quedan aplicados y los
            siguientes no se procesan.
            """;

    private final Scanner entrada;
    private final PrintStream salida;
    private final Map<String, Pozo> pozos = new LinkedHashMap<>();
    private String activo;

    public ConsolaPozos(Scanner entrada, PrintStream salida) {
        this.entrada = entrada;
        this.salida = salida;
    }

    public void ejecutar() {
        salida.print(BIENVENIDA);
        while (true) {
            salida.print(MENU);
            String opcion = leer("Opción: ");
            if (opcion == null || opcion.equals("0")) {
                salida.println("¡Hasta luego!");
                return;
            }
            switch (opcion) {
                case "1" -> crearPozo();
                case "2" -> elegirPozo();
                case "3" -> enviarComandos();
                case "4" -> listarPozos();
                case "5" -> salida.print(AYUDA);
                default -> error("'" + opcion + "' no es una opción del menú");
            }
        }
    }

    private void crearPozo() {
        String nombre = leer("Nombre del pozo: ");
        if (nombre == null) {
            return;
        }
        if (nombre.isEmpty()) {
            error("el nombre no puede estar vacío");
            return;
        }
        if (pozos.containsKey(nombre)) {
            error("ya existe un pozo llamado '" + nombre + "'");
            return;
        }
        while (true) {
            String texto = leer("Producción normal en m3 (vacío para cancelar): ");
            if (texto == null || texto.isEmpty()) {
                return;
            }
            try {
                pozos.put(nombre, Pozo.conProduccionNormalDe(new BigDecimal(texto)));
                activo = nombre;
                salida.println("  Pozo '" + nombre + "' creado. Ahora es el pozo activo.");
                return;
            } catch (NumberFormatException e) {
                error("'" + texto + "' no es un número");
            } catch (PozoException e) {
                error(e.getMessage());
            }
        }
    }

    private void elegirPozo() {
        if (pozos.isEmpty()) {
            error("todavía no hay pozos; creá uno con la opción 1");
            return;
        }
        listarPozos();
        String eleccion = leer("Número o nombre del pozo: ");
        if (eleccion == null) {
            return;
        }
        String nombre = buscar(eleccion);
        if (nombre == null) {
            error("no hay ningún pozo '" + eleccion + "'");
            return;
        }
        activo = nombre;
        salida.println("  Pozo activo: " + nombre);
    }

    private String buscar(String eleccion) {
        if (pozos.containsKey(eleccion)) {
            return eleccion;
        }
        List<String> nombres = new ArrayList<>(pozos.keySet());
        try {
            int numero = Integer.parseInt(eleccion);
            return numero >= 1 && numero <= nombres.size() ? nombres.get(numero - 1) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void enviarComandos() {
        if (activo == null) {
            error("todavía no hay pozos; creá uno con la opción 1");
            return;
        }
        Pozo pozo = pozos.get(activo);
        salida.println("  Enviando comandos a '" + activo + "' (o c + - p a r). Línea vacía para volver al menú.");
        mostrarEstado(pozo);
        while (true) {
            String comandos = leer(activo + "> ");
            if (comandos == null || comandos.isEmpty()) {
                return;
            }
            try {
                pozo.procesar(comandos);
            } catch (PozoException e) {
                error(e.getMessage());
            }
            mostrarEstado(pozo);
        }
    }

    private void listarPozos() {
        if (pozos.isEmpty()) {
            salida.println("  (todavía no hay pozos)");
            return;
        }
        int ancho = "Pozo".length();
        for (String nombre : pozos.keySet()) {
            ancho = Math.max(ancho, nombre.length());
        }
        String formato = "  %s %-3s %-" + ancho + "s  %-13s  %11s  %6s  %s%n";
        salida.println();
        salida.printf(formato, " ", "#", "Pozo", "Condición", "Normal (m3)", "Choke", "Acumulada (m3)");
        int numero = 1;
        for (Map.Entry<String, Pozo> par : pozos.entrySet()) {
            Pozo pozo = par.getValue();
            salida.printf(formato,
                    par.getKey().equals(activo) ? "*" : " ",
                    numero++ + ".",
                    par.getKey(),
                    pozo.condicionOperativa(),
                    pozo.produccionNormal().toPlainString(),
                    pozo.aperturaDelChoke() + "%",
                    pozo.produccionAcumulada().toPlainString());
        }
        salida.println("  (* = pozo activo)");
    }

    private void mostrarEstado(Pozo pozo) {
        salida.println("  condición = " + pozo.condicionOperativa()
                + " | choke = " + pozo.aperturaDelChoke() + "%"
                + " | acumulada = " + pozo.produccionAcumulada().toPlainString() + " m3");
    }

    private void error(String mensaje) {
        salida.println("  ERROR: " + mensaje);
    }

    private String leer(String mensaje) {
        salida.print(mensaje);
        return entrada.hasNextLine() ? entrada.nextLine().trim() : null;
    }
}
