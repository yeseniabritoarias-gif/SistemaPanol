package cl.aiep.panol;

import java.sql.Connection;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        // 1. Comprobar la conexión a la base de datos al iniciar
        try (Connection conexion = Conexion.conectar()) {
            System.out.println("Conectado a la base de datos panol.");
        } catch (Exception e) {
            System.out.println("Error al conectar: " + e.getMessage());
            System.out.println("Revise que Docker y PostgreSQL estén encendidos.");
            return;
        }

        // 2. Menú principal
        Scanner teclado = new Scanner(System.in);
        int opcion = 0;

        while (opcion != 4) {
            System.out.println();
            System.out.println("=== SISTEMA DE PAÑOL ===");
            System.out.println("1. Herramientas");
            System.out.println("2. Trabajadores");
            System.out.println("3. Préstamos");
            System.out.println("4. Salir");
            System.out.print("Seleccione una opción: ");

            String entrada = teclado.nextLine();

            try {
                opcion = Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                opcion = 0;
            }

            switch (opcion) {
                case 1 -> System.out.println("Módulo Herramientas (en construcción)");
                case 2 -> System.out.println("Módulo Trabajadores (en construcción)");
                case 3 -> System.out.println("Módulo Préstamos (en construcción)");
                case 4 -> System.out.println("Gracias por usar el Sistema de Pañol. Hasta luego.");
                default -> System.out.println("Opción no válida. Ingrese un número del 1 al 4.");
            }
        }

        teclado.close();
    }
}