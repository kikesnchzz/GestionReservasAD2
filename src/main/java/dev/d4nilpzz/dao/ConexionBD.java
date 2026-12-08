package dev.d4nilpzz.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mariadb://localhost:3307/gestion_reservas_centro";
    private static final String USER = "reservas";
    private static final String PASS = "reservas";

    private ConexionBD() {}

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void probar() throws SQLException {
        try (Connection c = getConexion()) {
            System.out.println("Conectado a la BD");
        }
    }
}
