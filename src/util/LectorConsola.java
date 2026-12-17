package util;

import java.util.Scanner;

public class LectorConsola {

    // Leer un número entero
    public static int leerEntero(Scanner teclado, String mensaje) {

        System.out.print(mensaje);

        while (!teclado.hasNextInt()) {
            System.out.println(ColoresANSI.ROJO + "Error: debes introducir un numero entero." + ColoresANSI.RESET);
            teclado.nextLine();
            System.out.print(mensaje);
        }

        int numero = teclado.nextInt();
        teclado.nextLine();

        return numero;
    }

    // Leer un número decimal
    public static double leerDecimal(Scanner teclado, String mensaje) {

        System.out.print(mensaje);

        while (!teclado.hasNextDouble()) {
            System.out.println(ColoresANSI.ROJO + "Error: debes introducir un numero decimal." + ColoresANSI.RESET);
            teclado.nextLine();
            System.out.print(mensaje);
        }

        double numero = teclado.nextDouble();
        teclado.nextLine();

        return numero;
    }

    // Leer un texto
    public static String leerTexto(Scanner teclado, String mensaje) {

        System.out.print(mensaje);

        while (!teclado.hasNextLine()) {
            teclado.nextLine();
        }

        String texto = teclado.nextLine().trim();

        while (texto.isEmpty()) {
            System.out.println(ColoresANSI.ROJO + "Error: no puedes dejar el texto vacio." + ColoresANSI.RESET);
            System.out.print(mensaje);
            texto = teclado.nextLine().trim();
        }

        return texto;
    }

    // Leer una respuesta de si o no
    public static boolean leerSiNo(Scanner teclado, String mensaje) {

        System.out.print(mensaje);

        String respuesta = teclado.nextLine().trim();

        while (!respuesta.equalsIgnoreCase("s")
                && !respuesta.equalsIgnoreCase("n")) {

            System.out.println(ColoresANSI.ROJO + "Error: introduce S o N." + ColoresANSI.RESET);
            System.out.print(mensaje);
            respuesta = teclado.nextLine().trim();
        }

        return respuesta.equalsIgnoreCase("s");
    }
}
