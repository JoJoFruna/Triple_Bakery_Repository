package com.example.triplebakeryproject.DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/*
 * Clase que centraliza la conexión a la base de datos.
 * Tiene los datos de conexión en un solo lugar, un método para abrir la conexión
 * y métodos para cerrar los recursos después de usarlos.
 */
public class Datasource {

    private static final String URL = "jdbc:mysql://localhost:3306/triple_bakery";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Abre una conexión nueva cada vez que se llama
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Cierra la conexión, la sentencia y el resultado (se usa después de un SELECT)
    public void cerrar(Connection con, PreparedStatement st, ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar el ResultSet: " + e.getMessage());
        }
        cerrar(con, st);
    }

    // Sobrecarga: cierra la conexión y la sentencia (se usa después de un INSERT, UPDATE o DELETE)
    public void cerrar(Connection con, PreparedStatement st) {
        try {
            if (st != null) {
                st.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar el PreparedStatement: " + e.getMessage());
        }
        try {
            if (con != null) {
                con.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar la conexión: " + e.getMessage());
        }
    }
}
