package com.example.triplebakeryproject.DAO;

import com.example.triplebakeryproject.Modelo.Cliente;

import java.sql.SQLException;

public interface ClienteDAO {

    Cliente findByRut(String rut) throws SQLException;

    boolean add(Cliente nuevo) throws SQLException;
}
