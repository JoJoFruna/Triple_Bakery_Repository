package com.example.triplebakeryproject.DAO;

import com.example.triplebakeryproject.Modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteDAOImpl implements ClienteDAO {
    private Datasource ds;
    private Connection con;

    public ClienteDAOImpl() {
        this.ds = new Datasource();
        this.con = ds.getConnection();
    }

    @Override
    public Cliente findByRut(String rut) throws SQLException {
        Cliente buscado = null;

        String query = "select * from cliente where rut = ?";
        PreparedStatement st = con.prepareStatement(query);
        st.setString(1, rut);
        ResultSet rs = st.executeQuery();

        if (rs.next()) {
            buscado = new Cliente(
                    rs.getString("rut"),
                    rs.getString("nombre"),
                    rs.getString("telefono"));
        }
        return buscado;
    }

    @Override
    public boolean add(Cliente nuevo) throws SQLException {
        String query = "insert into cliente (rut, nombre, telefono) values(?,?,?)";
        PreparedStatement st = con.prepareStatement(query);
        st.setString(1, nuevo.getRut());
        st.setString(2, nuevo.getNombre());
        st.setString(3, nuevo.getTelefono());
        int row = st.executeUpdate();
        return row > 0;
    }
}
