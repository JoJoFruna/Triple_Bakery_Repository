package com.example.triplebakeryproject.Repository;

import com.example.triplebakeryproject.DAO.ClienteDAO;
import com.example.triplebakeryproject.DAO.PedidoDAO;
import com.example.triplebakeryproject.DAO.PersistenciaException;
import com.example.triplebakeryproject.Modelo.Cliente;
import com.example.triplebakeryproject.Modelo.Cupcake;
import com.example.triplebakeryproject.Modelo.Pedido;
import com.example.triplebakeryproject.Modelo.Torta;

import java.util.List;

public class PedidoRepository {


    private static final int MAX_PEDIDOS_POR_CLIENTE = 3;
    private static final int MAX_TORTAS_ACTIVAS = 5;
    private static final int MAX_CUPCAKES_ACTIVOS = 8;


    private PedidoDAO pedidoDAO;
    private ClienteDAO clienteDAO;


    public PedidoRepository(PedidoDAO pedidoDAO, ClienteDAO clienteDAO) {
        this.pedidoDAO = pedidoDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<Pedido> getAllPedidos() throws PersistenciaException {
        return pedidoDAO.findAll();
    }

    public Cliente buscarCliente(String rut) throws PersistenciaException {
        return clienteDAO.findByRut(rut);
    }


    public void agregarPedido(Pedido pedido) throws PersistenciaException {

        validarCliente(pedido.getCliente());
        validarPedido(pedido);
        validarFechaEntrega(pedido.getFechaEntrega());


        if (pedidoDAO.findByCodigo(pedido.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un pedido con el código " + pedido.getCodigo() + ".");
        }


        validarLimitePorCliente(pedido.getCliente().getRut());
        validarCapacidadPorTipo(pedido.getTipo());


        if (clienteDAO.findByRut(pedido.getCliente().getRut()) == null) {
            if (!clienteDAO.add(pedido.getCliente())) {
                throw new IllegalArgumentException("No se pudo registrar el cliente.");
            }
        }
        if (!pedidoDAO.add(pedido)) {
            throw new IllegalArgumentException("No se pudo registrar el pedido.");
        }
    }


    public void editarPedido(Pedido pedido) throws PersistenciaException {
        Pedido actual = pedidoDAO.findByCodigo(pedido.getCodigo());
        if (actual == null) {
            throw new IllegalArgumentException("No existe un pedido con el código " + pedido.getCodigo() + ".");
        }

        validarPedido(pedido);

        if (!pedido.getFechaEntrega().equals(actual.getFechaEntrega())) {
            validarFechaEntrega(pedido.getFechaEntrega());
        }

        if (!pedidoDAO.update(pedido)) {
            throw new IllegalArgumentException("No se pudo actualizar el pedido " + pedido.getCodigo() + ".");
        }
    }


    public void avanzarEstado(Pedido pedido) throws PersistenciaException {
        if (!pedido.avanzarEstado()) {
            throw new IllegalArgumentException("El pedido " + pedido.getCodigo() + " ya fue entregado.");
        }
        if (!pedidoDAO.update(pedido)) {
            throw new IllegalArgumentException("No se pudo actualizar el pedido " + pedido.getCodigo() + ".");
        }
    }


    public void cambiarFechaEntrega(Pedido pedido, String nuevaFecha) throws PersistenciaException {
        validarFechaEntrega(nuevaFecha);
        pedido.setFechaEntrega(nuevaFecha);
        if (!pedidoDAO.update(pedido)) {
            throw new IllegalArgumentException("No se pudo actualizar el pedido " + pedido.getCodigo() + ".");
        }
    }

    public void eliminarPedido(Pedido pedido) throws PersistenciaException {
        if (!pedidoDAO.deleteByCodigo(pedido.getCodigo())) {
            throw new IllegalArgumentException("No se encontró el pedido " + pedido.getCodigo() + " para eliminarlo.");
        }
    }


    private void validarLimitePorCliente(String rut) throws PersistenciaException {
        if (pedidoDAO.contarPorCliente(rut) >= MAX_PEDIDOS_POR_CLIENTE) {
            throw new IllegalArgumentException("El cliente " + rut + " ya tiene "
                    + MAX_PEDIDOS_POR_CLIENTE + " pedidos asociados, que es el máximo permitido.");
        }
    }


    private void validarCapacidadPorTipo(String tipo) throws PersistenciaException {
        int activos = pedidoDAO.contarActivosPorTipo(tipo);
        int maximo;
        if (tipo.equals("Torta")) {
            maximo = MAX_TORTAS_ACTIVAS;
        } else {
            maximo = MAX_CUPCAKES_ACTIVOS;
        }
        if (activos >= maximo) {
            throw new IllegalArgumentException("Se alcanzó la capacidad máxima de pedidos de tipo "
                    + tipo + " activos (" + maximo + ").");
        }
    }


    private void validarCliente(Cliente cliente) {
        if (!rutValido(cliente.getRut())) {
            throw new IllegalArgumentException("El RUT debe tener 7 u 8 dígitos, un guion y un dígito verificador (número o K). Ej: 12345678-K");
        }
        if (cliente.getNombre() == null || cliente.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        if (cliente.getTelefono() == null || cliente.getTelefono().length() != 9 || !sonDigitos(cliente.getTelefono())) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
    }

    private void validarPedido(Pedido pedido) {
        if (!codigoValido(pedido.getCodigo())) {
            throw new IllegalArgumentException("El código debe tener el formato PED-XXXX (4 dígitos). Ej: PED-0001");
        }
        if (!estaEnLista(pedido.getSabor(), Pedido.SABORES)) {
            throw new IllegalArgumentException("Debe seleccionar un sabor de bizcocho válido.");
        }

        if (pedido.getTipo().equals("Torta")) {
            Torta torta = (Torta) pedido;
            if (torta.getPorciones() < Torta.MIN_PORCIONES || torta.getPorciones() > Torta.MAX_PORCIONES) {
                throw new IllegalArgumentException("La cantidad de porciones debe estar entre "
                        + Torta.MIN_PORCIONES + " y " + Torta.MAX_PORCIONES + ".");
            }
            if (!estaEnLista(torta.getRelleno(), Torta.RELLENOS)) {
                throw new IllegalArgumentException("Debe seleccionar un relleno válido.");
            }
        } else if (pedido.getTipo().equals("Cupcake")) {
            Cupcake cupcake = (Cupcake) pedido;
            if (cupcake.getUnidades() < Cupcake.MIN_UNIDADES || cupcake.getUnidades() > Cupcake.MAX_UNIDADES) {
                throw new IllegalArgumentException("La cantidad de unidades debe estar entre "
                        + Cupcake.MIN_UNIDADES + " y " + Cupcake.MAX_UNIDADES + ".");
            }
            if (!estaEnLista(cupcake.getCobertura(), Cupcake.COBERTURAS)) {
                throw new IllegalArgumentException("Debe seleccionar una cobertura válida.");
            }
        }
    }


    private void validarFechaEntrega(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar una fecha de entrega.");
        }
        if (!fechaValida(fecha)) {
            throw new IllegalArgumentException("La fecha debe tener el formato dd-mm-aaaa y ser una fecha real. Ej: 20-12-2026");
        }
        if (fechaComoNumero(fecha) < hoyComoNumero()) {
            throw new IllegalArgumentException("La fecha de entrega debe ser igual o posterior a hoy.");
        }
    }


    private boolean fechaValida(String fecha) {
        if (fecha.length() != 10 || fecha.charAt(2) != '-' || fecha.charAt(5) != '-') {
            return false;
        }
        String textoDia = fecha.substring(0, 2);
        String textoMes = fecha.substring(3, 5);
        String textoAnio = fecha.substring(6, 10);
        if (!sonDigitos(textoDia) || !sonDigitos(textoMes) || !sonDigitos(textoAnio)) {
            return false;
        }

        int dia = Integer.parseInt(textoDia);
        int mes = Integer.parseInt(textoMes);
        int anio = Integer.parseInt(textoAnio);

        if (mes < 1 || mes > 12) {
            return false;
        }
        return dia >= 1 && dia <= diasDelMes(mes, anio);
    }


    private int diasDelMes(int mes, int anio) {
        if (mes == 2) {
            boolean bisiesto = (anio % 4 == 0 && anio % 100 != 0) || anio % 400 == 0;
            if (bisiesto) {
                return 29;
            }
            return 28;
        }
        if (mes == 4 || mes == 6 || mes == 9 || mes == 11) {
            return 30;
        }
        return 31;
    }


    private int fechaComoNumero(String fecha) {
        int dia = Integer.parseInt(fecha.substring(0, 2));
        int mes = Integer.parseInt(fecha.substring(3, 5));
        int anio = Integer.parseInt(fecha.substring(6, 10));
        return anio * 10000 + mes * 100 + dia;
    }

    private int hoyComoNumero() {
        java.time.LocalDate hoy = java.time.LocalDate.now();
        return hoy.getYear() * 10000 + hoy.getMonthValue() * 100 + hoy.getDayOfMonth();
    }


    private boolean codigoValido(String codigo) {
        return codigo != null
                && codigo.length() == 8
                && codigo.startsWith("PED-")
                && sonDigitos(codigo.substring(4));
    }


    private boolean rutValido(String rut) {
        if (rut == null) {
            return false;
        }
        int guion = rut.indexOf("-");
        if (guion == -1) {
            return false;
        }
        String numero = rut.substring(0, guion);
        String verificador = rut.substring(guion + 1);

        if (numero.length() < 7 || numero.length() > 8 || !sonDigitos(numero)) {
            return false;
        }
        return verificador.length() == 1
                && (sonDigitos(verificador) || verificador.equalsIgnoreCase("K"));
    }


    private boolean sonDigitos(String texto) {
        if (texto.isEmpty()) {
            return false;
        }
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }


    private boolean estaEnLista(String valor, String[] opciones) {
        if (valor == null) {
            return false;
        }
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return true;
            }
        }
        return false;
    }
}
