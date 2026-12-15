package com.example.triplebakeryproject.DAO;

import com.example.triplebakeryproject.Modelo.Pedido;

import java.sql.SQLException;
import java.util.List;

public interface PedidoDAO {

    List<Pedido> findAll() throws SQLException;

    Pedido findByCodigo(String codigo) throws SQLException;

    boolean add(Pedido nuevo) throws SQLException;

    boolean update(Pedido pedido) throws SQLException;

    boolean deleteByCodigo(String codigo) throws SQLException;

    int contarPorCliente(String rut) throws SQLException;

    int contarActivosPorTipo(String tipo) throws SQLException;
}
