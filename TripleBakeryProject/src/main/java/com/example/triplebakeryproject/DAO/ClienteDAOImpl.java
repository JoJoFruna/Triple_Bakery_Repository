package com.example.triplebakeryproject.DAO;

import com.example.triplebakeryproject.Modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteDAOImpl implements ClienteDAO {
    private Datasource ds;

    public ClienteDAOImpl() {
        this.ds = new Datasource();
    }

    @Override
    public Cliente findByRut(String rut) throws PersistenciaException {
        Cliente buscado = null;
        String query = "select * from cliente where rut = ?";

        Connection con = null;
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            con = ds.getConnection();
            st = con.prepareStatement(query);
            st.setString(1, rut);
            rs = st.executeQuery();

            if (rs.next()) {
                buscado = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"));
            }
            return buscado;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el cliente " + rut + " en la base de datos.", e);
        } finally {
            ds.cerrar(con, st, rs);
        }
    }

    @Override
    public boolean add(Cliente nuevo) throws PersistenciaException {
        String query = "insert into cliente (rut, nombre, telefono) values(?,?,?)";

        Connection con = null;
        PreparedStatement st = null;
        try {
            con = ds.getConnection();
            st = con.prepareStatement(query);
            st.setString(1, nuevo.getRut());
            st.setString(2, nuevo.getNombre());
            st.setString(3, nuevo.getTelefono());
            int row = st.executeUpdate();
            return row > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el cliente " + nuevo.getRut() + " en la base de datos.", e);
        } finally {
            ds.cerrar(con, st);
        }
    }
}
