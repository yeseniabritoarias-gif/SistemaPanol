package cl.aiep.panol;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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
                case 2 -> buscar(teclado);
                case 3 -> actualizar(teclado);
                case 4 -> System.out.println("Opción en construcción.");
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

            System.out.println("Herramienta registrada correctamente.");

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                System.out.println("El código ya está registrado.");
            } else {
                System.out.println("Error al registrar: " + e.getMessage());
            }
        }
    }

    // HU-02 Buscar herramientas
    private static void buscar(Scanner teclado) {
        System.out.print("Ingrese código o parte del nombre (Enter para ver todas): ");
        String texto = teclado.nextLine().trim();

        String sql = "SELECT codigo, nombre, categoria, estado, ubicacion FROM herramienta "
                + "WHERE codigo ILIKE ? OR nombre ILIKE ? ORDER BY codigo";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, "%" + texto + "%");
            consulta.setString(2, "%" + texto + "%");

            try (ResultSet resultado = consulta.executeQuery()) {
                boolean hayResultados = false;

                while (resultado.next()) {
                    if (!hayResultados) {
                        System.out.printf("%-10s %-25s %-20s %-15s %-15s%n",
                                "CÓDIGO", "NOMBRE", "CATEGORÍA", "ESTADO", "UBICACIÓN");
                        hayResultados = true;
                    }

                    String ubicacion = resultado.getString("ubicacion");

                    System.out.printf("%-10s %-25s %-20s %-15s %-15s%n",
                            resultado.getString("codigo"),
                            resultado.getString("nombre"),
                            resultado.getString("categoria"),
                            resultado.getString("estado"),
                            ubicacion == null ? "-" : ubicacion);
                }

                if (!hayResultados) {
                    System.out.println("No se encontraron resultados.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar: " + e.getMessage());
        }
    }

    // HU-03 Actualizar herramienta
    private static void actualizar(Scanner teclado) {
        System.out.print("Ingrese el código de la herramienta a actualizar: ");
        String codigoActual = teclado.nextLine().trim().toUpperCase();

        String nombreActual;
        String estadoActual;
        String ubicacionActual;

        // 1. Buscar la herramienta y mostrar sus datos actuales
        String sqlBuscar = "SELECT nombre, estado, ubicacion FROM herramienta WHERE codigo = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sqlBuscar)) {

            consulta.setString(1, codigoActual);

            try (ResultSet resultado = consulta.executeQuery()) {
                if (!resultado.next()) {
                    System.out.println("No se encontraron resultados.");
                    return;
                }
                nombreActual = resultado.getString("nombre");
                estadoActual = resultado.getString("estado");
                ubicacionActual = resultado.getString("ubicacion");
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar: " + e.getMessage());
            return;
        }

        if ("Dada de baja".equals(estadoActual)) {
            System.out.println("No se puede actualizar una herramienta dada de baja.");
            return;
        }

        // 2. Pedir los datos nuevos (Enter = mantener el valor actual)
        System.out.println("Presione Enter para mantener el valor actual.");

        System.out.print("Nuevo código [" + codigoActual + "]: ");
        String nuevoCodigo = teclado.nextLine().trim().toUpperCase();
        if (nuevoCodigo.isEmpty()) {
            nuevoCodigo = codigoActual;
        }
        if (nuevoCodigo.length() > 10) {
            System.out.println("El código no puede tener más de 10 caracteres.");
            return;
        }

        System.out.print("Nuevo nombre [" + nombreActual + "]: ");
        String nuevoNombre = teclado.nextLine().trim();
        if (nuevoNombre.isEmpty()) {
            nuevoNombre = nombreActual;
        }

        System.out.print("Nueva ubicación [" + (ubicacionActual == null ? "-" : ubicacionActual) + "]: ");
        String nuevaUbicacion = teclado.nextLine().trim();
        if (nuevaUbicacion.isEmpty()) {
            nuevaUbicacion = ubicacionActual;
        }

        System.out.print("Nuevo estado: 1) Disponible 2) En mantención [" + estadoActual + "]: ");
        String nuevoEstado = switch (teclado.nextLine().trim()) {
            case "" -> estadoActual;
            case "1" -> "Disponible";
            case "2" -> "En mantención";
            default -> null;
        };

        if (nuevoEstado == null) {
            System.out.println("Estado no válido. No se guardaron los cambios.");
            return;
        }

        // Criterio 2: una herramienta prestada no cambia de estado aquí
        if ("Prestada".equals(estadoActual) && !nuevoEstado.equals(estadoActual)) {
            System.out.println("La herramienta está prestada. Registre la devolución para cambiar su estado.");
            return;
        }

        // 3. Guardar los cambios
        String sqlActualizar = "UPDATE herramienta SET codigo = ?, nombre = ?, ubicacion = ?, estado = ? "
                + "WHERE codigo = ?";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sqlActualizar)) {

            consulta.setString(1, nuevoCodigo);
            consulta.setString(2, nuevoNombre);
            consulta.setString(3, nuevaUbicacion);
            consulta.setString(4, nuevoEstado);
            consulta.setString(5, codigoActual);
            consulta.executeUpdate();

            // Criterio 1: los cambios quedan guardados
            System.out.println("Herramienta actualizada correctamente.");

        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                // Criterio 3: el nuevo código ya existe
                System.out.println("El código ya está registrado. No se guardaron los cambios.");
            } else if ("23503".equals(e.getSQLState())) {
                System.out.println("No se puede cambiar el código: la herramienta tiene préstamos registrados.");
            } else {
                System.out.println("Error al actualizar: " + e.getMessage());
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