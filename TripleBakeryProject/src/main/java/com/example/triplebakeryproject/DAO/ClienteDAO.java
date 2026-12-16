package com.example.triplebakeryproject.DAO;

import com.example.triplebakeryproject.Modelo.Cliente;


public interface ClienteDAO {

    Cliente findByRut(String rut) throws PersistenciaException;

    boolean add(Cliente nuevo) throws PersistenciaException;
}
