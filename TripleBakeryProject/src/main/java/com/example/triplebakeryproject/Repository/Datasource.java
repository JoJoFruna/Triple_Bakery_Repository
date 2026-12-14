package com.example.triplebakeryproject.Repository;

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.SQLException;

public class Datasource {
    private Connection connection;

    public Datasource() {
        try {
            String url = "jdbc:mysql://localhost:3306/triple_bakery";
            String user = "root";
            String password = "";
            connection = DriverManager.getConnection(url, user, password);
        } catch (SQLException ex) {
            System.out.println(ex.getMessage());
        }
    }

    public Connection getConnection() {
        return connection;
    }
}

