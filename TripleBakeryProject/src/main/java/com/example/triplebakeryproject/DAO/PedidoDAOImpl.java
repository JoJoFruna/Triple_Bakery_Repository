package com.example.triplebakeryproject.DAO;

import com.example.triplebakeryproject.Modelo.Cliente;
import com.example.triplebakeryproject.Modelo.Cupcake;
import com.example.triplebakeryproject.Modelo.Pedido;
import com.example.triplebakeryproject.Modelo.Torta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {
    private Datasource ds;

    public PedidoDAOImpl() {
        this.ds = new Datasource();
    }

    @Override
    public List<Pedido> findAll() throws PersistenciaException {
        List<Pedido> lista = new ArrayList<>();
        String query = "select *\n" +
                       "from pedido\n" +
                       "inner join cliente\n" +
                       "on pedido.rut_cliente = cliente.rut\n" +
                       "order by pedido.codigo";

        Connection con = null;
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            con = ds.getConnection();
            st = con.prepareStatement(query);
            rs = st.executeQuery();

            while (rs.next()) {
                lista.add(crearPedido(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los pedidos desde la base de datos.", e);
        } finally {
            ds.cerrar(con, st, rs);
        }
    }

    @Override
    public Pedido findByCodigo(String codigo) throws PersistenciaException {
        Pedido buscado = null;
        String query = "select *\n" +
                       "from pedido\n" +
                       "inner join cliente\n" +
                       "on pedido.rut_cliente = cliente.rut\n" +
                       "where pedido.codigo = ?";

        Connection con = null;
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            con = ds.getConnection();
            st = con.prepareStatement(query);
            st.setString(1, codigo);
            rs = st.executeQuery();

            if (rs.next()) {
                buscado = crearPedido(rs);
            }
            return buscado;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el pedido " + codigo + " en la base de datos.", e);
        } finally {
            ds.cerrar(con, st, rs);
        }
    }

    @Override
    public boolean add(Pedido nuevo) throws PersistenciaException {
        String query = "insert into pedido (codigo, tipo, sabor, fecha_entrega, estado, porciones, relleno, unidades, cobertura, rut_cliente)\n" +
                       "values(?,?,?,?,?,?,?,?,?,?)";

        Connection con = null;
        PreparedStatement st = null;
        try {
            con = ds.getConnection();
            st = con.prepareStatement(query);
            st.setString(1, nuevo.getCodigo());
            st.setString(2, nuevo.getTipo());
            st.setString(3, nuevo.getSabor());
            st.setString(4, aFormatoBD(nuevo.getFechaEntrega()));
            st.setString(5, nuevo.getEstado());
            llenarDatosPropios(st, nuevo, 6);
            st.setString(10, nuevo.getCliente().getRut());
            int row = st.executeUpdate();
            return row > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el pedido " + nuevo.getCodigo() + " en la base de datos.", e);
        } finally {
            ds.cerrar(con, st);
        }
    }

    @Override
    public boolean deleteByCodigo(String codigo) throws PersistenciaException {
        String query = "delete from pedido where codigo=?";

        Connection con = null;
        PreparedStatement st = null;
        try {
            con = ds.getConnection();
            st = con.prepareStatement(query);
            st.setString(1, codigo);
            int row = st.executeUpdate();
            return row > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el pedido " + codigo + " de la base de datos.", e);
        } finally {
            ds.cerrar(con, st);
        }
    }

    @Override
    public boolean update(Pedido pedido) throws PersistenciaException {
        String query = "update pedido\n" +
                       "set sabor=?, fecha_entrega=?, estado=?, porciones=?, relleno=?, unidades=?, cobertura=?, rut_cliente=?\n" +
                       "where codigo=?";

        Connection con = null;
        PreparedStatement st = null;
        try {
            con = ds.getConnection();
            st = con.prepareStatement(query);
            st.setString(1, pedido.getSabor());
            st.setString(2, aFormatoBD(pedido.getFechaEntrega()));
            st.setString(3, pedido.getEstado());
            llenarDatosPropios(st, pedido, 4);
            st.setString(8, pedido.getCliente().getRut());
            st.setString(9, pedido.getCodigo());
            int row = st.executeUpdate();
            return row > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el pedido " + pedido.getCodigo() + " en la base de datos.", e);
        } finally {
            ds.cerrar(con, st);
        }
    }

    @Override
    public int contarPorCliente(String rut) throws PersistenciaException {
        String query = "select count(*) from pedido where rut_cliente = ?";

        Connection con = null;
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            con = ds.getConnection();
            st = con.prepareStatement(query);
            st.setString(1, rut);
            rs = st.executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron contar los pedidos del cliente " + rut + ".", e);
        } finally {
            ds.cerrar(con, st, rs);
        }
    }

    @Override
    public int contarActivosPorTipo(String tipo) throws PersistenciaException {
        String query = "select count(*) from pedido where tipo = ? and estado <> 'Entregado'";

        Connection con = null;
        PreparedStatement st = null;
        ResultSet rs = null;
        try {
            con = ds.getConnection();
            st = con.prepareStatement(query);
            st.setString(1, tipo);
            rs = st.executeQuery();
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron contar los pedidos activos de tipo " + tipo + ".", e);
        } finally {
            ds.cerrar(con, st, rs);
        }
    }


    private Pedido crearPedido(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("telefono"));

        String codigo = rs.getString("codigo");
        String sabor = rs.getString("sabor");
        String fecha = aFormatoApp(rs.getString("fecha_entrega"));
        String estado = rs.getString("estado");

        if (rs.getString("tipo").equalsIgnoreCase("Torta")) {
            return new Torta(codigo, sabor, fecha, estado, cliente,
                    rs.getInt("porciones"), rs.getString("relleno"));
        } else {
            return new Cupcake(codigo, sabor, fecha, estado, cliente,
                    rs.getInt("unidades"), rs.getString("cobertura"));
        }
    }


    private void llenarDatosPropios(PreparedStatement st, Pedido pedido, int posicion) throws SQLException {
        st.setNull(posicion, java.sql.Types.INTEGER);
        st.setNull(posicion + 1, java.sql.Types.VARCHAR);
        st.setNull(posicion + 2, java.sql.Types.INTEGER);
        st.setNull(posicion + 3, java.sql.Types.VARCHAR);

        if (pedido.getTipo().equals("Torta")) {
            Torta torta = (Torta) pedido;
            st.setInt(posicion, torta.getPorciones());
            st.setString(posicion + 1, torta.getRelleno());
        } else if (pedido.getTipo().equals("Cupcake")) {
            Cupcake cupcake = (Cupcake) pedido;
            st.setInt(posicion + 2, cupcake.getUnidades());
            st.setString(posicion + 3, cupcake.getCobertura());
        }
    }


    private String aFormatoBD(String fecha) {
        String dia = fecha.substring(0, 2);
        String mes = fecha.substring(3, 5);
        String anio = fecha.substring(6, 10);
        return anio + "-" + mes + "-" + dia;
    }


    private String aFormatoApp(String fecha) {
        String anio = fecha.substring(0, 4);
        String mes = fecha.substring(5, 7);
        String dia = fecha.substring(8, 10);
        return dia + "-" + mes + "-" + anio;
    }
}
