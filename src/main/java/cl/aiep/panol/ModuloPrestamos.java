package cl.aiep.panol;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class ModuloPrestamos {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    // Submenú de préstamos
    public static void mostrarMenu(Scanner teclado) {
        int opcion = 0;

        while (opcion != 4) {
            System.out.println();
            System.out.println("--- PRÉSTAMOS ---");
            System.out.println("1. Registrar préstamo");
            System.out.println("2. Registrar devolución");
            System.out.println("3. Ver préstamos activos");
            System.out.println("4. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            try {
                opcion = Integer.parseInt(teclado.nextLine());
            } catch (NumberFormatException e) {
                opcion = 0;
            }

            switch (opcion) {
                case 1 -> registrar(teclado);
                case 2 -> System.out.println("Opción en construcción.");
                case 3 -> verActivos();
                case 4 -> System.out.println("Volviendo al menú principal...");
                default -> System.out.println("Opción no válida. Ingrese un número del 1 al 4.");
            }
        }
    }

    // HU-05 Registrar préstamo
    private static void registrar(Scanner teclado) {
        System.out.print("Ingrese el RUT del trabajador (ej: 11.111.111-1): ");
        String rut = teclado.nextLine().trim().toUpperCase();

        System.out.print("Ingrese el código de la herramienta: ");
        String codigo = teclado.nextLine().trim().toUpperCase();

        if (rut.isEmpty() || codigo.isEmpty()) {
            System.out.println("Complete los campos obligatorios: RUT y código.");
            return;
        }

        try (Connection conexion = Conexion.conectar()) {

            // 1. Revisar el trabajador
            String nombreTrabajador;
            boolean activo;

            try (PreparedStatement consulta = conexion.prepareStatement(
                    "SELECT nombre, activo FROM trabajador WHERE rut = ?")) {
                consulta.setString(1, rut);
                try (ResultSet resultado = consulta.executeQuery()) {
                    // Criterio 4: RUT no registrado
                    if (!resultado.next()) {
                        System.out.println("El trabajador no existe.");
                        return;
                    }
                    nombreTrabajador = resultado.getString("nombre");
                    activo = resultado.getBoolean("activo");
                }
            }

            if (!activo) {
                System.out.println("El trabajador está inactivo. No se puede registrar el préstamo.");
                return;
            }

            // 2. Revisar la herramienta
            String nombreHerramienta;
            String estado;

            try (PreparedStatement consulta = conexion.prepareStatement(
                    "SELECT nombre, estado FROM herramienta WHERE codigo = ?")) {
                consulta.setString(1, codigo);
                try (ResultSet resultado = consulta.executeQuery()) {
                    if (!resultado.next()) {
                        System.out.println("No se encontró la herramienta.");
                        return;
                    }
                    nombreHerramienta = resultado.getString("nombre");
                    estado = resultado.getString("estado");
                }
            }

            // Criterio 2: la herramienta debe estar Disponible
            if (!"Disponible".equals(estado)) {
                System.out.println("La herramienta no está disponible. Estado actual: " + estado);
                return;
            }

            // 3. Revisar el límite de préstamos (Criterio 3)
            try (PreparedStatement consulta = conexion.prepareStatement(
                    "SELECT COUNT(*) FROM prestamo WHERE rut_trabajador = ? AND fecha_devolucion_real IS NULL")) {
                consulta.setString(1, rut);
                try (ResultSet resultado = consulta.executeQuery()) {
                    resultado.next();
                    if (resultado.getInt(1) >= 3) {
                        System.out.println("Límite de préstamos alcanzado (máximo 3).");
                        return;
                    }
                }
            }

            // 4. Pedir la fecha de devolución
            System.out.print("¿En cuántos días la devolverá? (0 = hoy): ");
            int dias;
            try {
                dias = Integer.parseInt(teclado.nextLine().trim());
            } catch (NumberFormatException e) {
                dias = -1;
            }
            if (dias < 0) {
                System.out.println("Número de días no válido. No se registró el préstamo.");
                return;
            }
            LocalDate fechaEsperada = LocalDate.now().plusDays(dias);

            // 5. Guardar el préstamo y cambiar el estado de la herramienta (las dos cosas juntas)
            conexion.setAutoCommit(false);

            try (PreparedStatement insertar = conexion.prepareStatement(
                    "INSERT INTO prestamo (codigo_herramienta, rut_trabajador, fecha_devolucion_esperada) VALUES (?, ?, ?)");
                 PreparedStatement actualizar = conexion.prepareStatement(
                         "UPDATE herramienta SET estado = 'Prestada' WHERE codigo = ?")) {

                insertar.setString(1, codigo);
                insertar.setString(2, rut);
                insertar.setObject(3, fechaEsperada);
                insertar.executeUpdate();

                actualizar.setString(1, codigo);
                actualizar.executeUpdate();

                conexion.commit();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }

            // Criterio 1: préstamo guardado y herramienta Prestada
            System.out.println("Préstamo registrado correctamente.");
            System.out.println(nombreHerramienta + " entregada a " + nombreTrabajador
                    + ". Devolver el " + fechaEsperada.format(FORMATO_FECHA) + ".");

        } catch (SQLException e) {
            System.out.println("Error al registrar el préstamo: " + e.getMessage());
        }
    }

    // Lista los préstamos que todavía no se devuelven
    private static void verActivos() {
        String sql = "SELECT p.id, h.codigo, h.nombre AS herramienta, t.nombre AS trabajador, "
                + "p.fecha_salida, p.fecha_devolucion_esperada "
                + "FROM prestamo p "
                + "JOIN herramienta h ON h.codigo = p.codigo_herramienta "
                + "JOIN trabajador t ON t.rut = p.rut_trabajador "
                + "WHERE p.fecha_devolucion_real IS NULL ORDER BY p.id";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            boolean hayResultados = false;

            while (resultado.next()) {
                if (!hayResultados) {
                    System.out.printf("%-5s %-10s %-22s %-20s %-18s %-12s%n",
                            "N°", "CÓDIGO", "HERRAMIENTA", "TRABAJADOR", "SALIDA", "DEVOLVER");
                    hayResultados = true;
                }

                LocalDate esperada = resultado.getObject("fecha_devolucion_esperada", LocalDate.class);
                String devolver = esperada.format(FORMATO_FECHA);
                if (esperada.isBefore(LocalDate.now())) {
                    devolver += " (ATRASADO)";
                }

                System.out.printf("%-5d %-10s %-22s %-20s %-18s %-12s%n",
                        resultado.getInt("id"),
                        resultado.getString("codigo"),
                        resultado.getString("herramienta"),
                        resultado.getString("trabajador"),
                        resultado.getTimestamp("fecha_salida").toLocalDateTime().format(FORMATO_FECHA_HORA),
                        devolver);
            }

            if (!hayResultados) {
                System.out.println("No hay préstamos activos.");
            }

        } catch (SQLException e) {
            System.out.println("Error al listar préstamos: " + e.getMessage());
        }
    }
}