package org.example.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/cintaviva_db?useSSL=false&serverTimezone=America/Santiago";
    private static final String USER = "root";
    private static final String PASSWORD = "root"; // Cambia por tu clave de MySQL si tienes

    private DatabaseConnection() {
        // Evita instanciar la clase utilitaria
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
