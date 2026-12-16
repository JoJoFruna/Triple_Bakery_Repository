package com.example.triplebakeryproject.DAO;

import com.example.triplebakeryproject.Modelo.Pedido;

import java.util.List;

public interface PedidoDAO {

    List<Pedido> findAll() throws PersistenciaException;

    Pedido findByCodigo(String codigo) throws PersistenciaException;

    boolean add(Pedido nuevo) throws PersistenciaException;

    boolean update(Pedido pedido) throws PersistenciaException;

    boolean deleteByCodigo(String codigo) throws PersistenciaException;

    int contarPorCliente(String rut) throws PersistenciaException;

    int contarActivosPorTipo(String tipo) throws PersistenciaException;
}
