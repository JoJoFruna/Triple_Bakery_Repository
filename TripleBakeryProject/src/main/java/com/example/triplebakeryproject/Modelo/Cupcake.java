package com.example.triplebakeryproject.Modelo;

public class Cupcake extends Pedido {

    public static final String[] COBERTURAS = {"Buttercream", "Fondant", "Merengue Suizo", "Sin Cobertura"};
    public static final int MIN_UNIDADES = 6;
    public static final int MAX_UNIDADES = 72;

    private static final int PRECIO_POR_UNIDAD = 1200;
    private static final int RECARGO_FONDANT = 300;
    private static final int DESCUENTO_SIN_COBERTURA = 150;

    private int unidades;
    private String cobertura;


    public Cupcake(String codigo, String sabor, String fechaEntrega, Cliente cliente, int unidades, String cobertura) {
        super(codigo, "Cupcake", sabor, fechaEntrega, cliente);
        this.unidades = unidades;
        this.cobertura = cobertura;
    }


    public Cupcake(String codigo, String sabor, String fechaEntrega, String estado, Cliente cliente, int unidades, String cobertura) {
        super(codigo, "Cupcake", sabor, fechaEntrega, estado, cliente);
        this.unidades = unidades;
        this.cobertura = cobertura;
    }


    @Override
    public int calcularPrecio() {
        int precioUnidad = PRECIO_POR_UNIDAD;
        if (cobertura.equals("Fondant")) {
            precioUnidad = precioUnidad + RECARGO_FONDANT;
        } else if (cobertura.equals("Sin Cobertura")) {
            precioUnidad = precioUnidad - DESCUENTO_SIN_COBERTURA;
        }
        int precio = unidades * precioUnidad;
        precio = precio + VALOR_MANUFACTURA;
        return precio;
    }

    @Override
    public String generarResumenEtiqueta() {
        return "Código: " + getCodigo() + "\n" +
               "Tipo: " + getTipo() + "\n" +
               "Sabor: " + getSabor() + "\n" +
               "Unidades: " + unidades + "\n" +
               "Cobertura: " + cobertura;
    }


    public int getUnidades() {
        return unidades;
    }

    public void setUnidades(int unidades) {
        this.unidades = unidades;
    }

    public String getCobertura() {
        return cobertura;
    }

    public void setCobertura(String cobertura) {
        this.cobertura = cobertura;
    }
}
