package cl.aiep.panol;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class ModuloHerramientas {

    // Submenú de herramientas
    public static void mostrarMenu(Scanner teclado) {
        int opcion = 0;

        while (opcion != 5) {
            System.out.println();
            System.out.println("--- HERRAMIENTAS ---");
            System.out.println("1. Registrar herramienta");
            System.out.println("2. Buscar herramienta");
            System.out.println("3. Actualizar herramienta");
            System.out.println("4. Dar de baja herramienta");
            System.out.println("5. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(teclado.nextLine());
            } catch (NumberFormatException e) {
                opcion = 0;
            }

            switch (opcion) {
                case 1 -> registrar(teclado);
                case 2, 3, 4 -> System.out.println("Opción en construcción.");
                case 5 -> System.out.println("Volviendo al menú principal...");
                default -> System.out.println("Opción no válida. Ingrese un número del 1 al 5.");
            }
        }
    }

    // HU-01 Registrar herramienta
    private static void registrar(Scanner teclado) {
        System.out.print("Ingrese el código de la herramienta (ej: HER-001): ");
        String codigo = teclado.nextLine().trim().toUpperCase();

        System.out.print("Ingrese el nombre: ");
        String nombre = teclado.nextLine().trim();

        // Criterio 3: campos obligatorios
        if (codigo.isEmpty() || nombre.isEmpty()) {
            System.out.println("Complete los campos obligatorios: código y nombre.");
            return;
        }

        if (codigo.length() > 10) {
            System.out.println("El código no puede tener más de 10 caracteres.");
            return;
        }

        String categoria = pedirCategoria(teclado);
        if (categoria == null) {
            System.out.println("Categoría no válida. No se registró la herramienta.");
            return;
        }

        System.out.print("Ingrese la ubicación (ej: Estante B-3): ");
        String ubicacion = teclado.nextLine().trim();

        String sql = "INSERT INTO herramienta (codigo, nombre, categoria, ubicacion) VALUES (?, ?, ?, ?)";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, codigo);
            consulta.setString(2, nombre);
            consulta.setString(3, categoria);
            consulta.setString(4, ubicacion.isEmpty() ? null : ubicacion);
            consulta.executeUpdate();

            // Criterio 1: queda registrada (estado Disponible por defecto)
            System.out.println("Herramienta registrada correctamente.");

        } catch (SQLException e) {
            // Criterio 2: código repetido (23505 = dato duplicado en PostgreSQL)
            if ("23505".equals(e.getSQLState())) {
                System.out.println("El código ya está registrado.");
            } else {
                System.out.println("Error al registrar: " + e.getMessage());
            }
        }
    }

    // Pide la categoría con un número, para evitar errores de escritura
    private static String pedirCategoria(Scanner teclado) {
        System.out.println("Seleccione la categoría: 1) Herramienta manual 2) Eléctrica 3) EPP 4) Medición");
        System.out.print("Categoría: ");

        return switch (teclado.nextLine().trim()) {
            case "1" -> "Herramienta manual";
            case "2" -> "Eléctrica";
            case "3" -> "EPP";
            case "4" -> "Medición";
            default -> null;
        };
    }
}