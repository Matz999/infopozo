package infopozo.demo;

import java.util.Scanner;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        new ConsolaPozos(new Scanner(System.in), System.out).ejecutar();
    }
}
