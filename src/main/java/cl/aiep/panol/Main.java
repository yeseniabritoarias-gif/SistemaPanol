package cl.aiep.panol;

import java.sql.Connection;
import java.sql.DriverManager;

public class Main {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:5432/panol";
        String usuario = "postgres";
        String clave = "admin123";

        try (Connection conexion = DriverManager.getConnection(url, usuario, clave)) {
            System.out.println("¡Conexión exitosa a la base de datos panol!");
        } catch (Exception e) {
            System.out.println("Error al conectar: " + e.getMessage());
        }
    }
}