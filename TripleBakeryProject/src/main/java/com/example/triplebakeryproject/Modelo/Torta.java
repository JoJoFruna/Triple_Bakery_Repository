package com.example.triplebakeryproject.Modelo;

public class Torta extends Pedido {

    public static final String[] RELLENOS = {"Manjar-Nuez", "Frambuesa-Crema", "Ganache de Chocolate", "Pastelera"};
    public static final int MIN_PORCIONES = 10;
    public static final int MAX_PORCIONES = 100;

    private static final int PRECIO_POR_PORCION = 1500;
    private static final int RECARGO_RELLENO = 4000;

    private int porciones;
    private String relleno;


    public Torta(String codigo, String sabor, String fechaEntrega, Cliente cliente, int porciones, String relleno) {
        super(codigo, "Torta", sabor, fechaEntrega, cliente);
        this.porciones = porciones;
        this.relleno = relleno;
    }


    public Torta(String codigo, String sabor, String fechaEntrega, String estado, Cliente cliente, int porciones, String relleno) {
        super(codigo, "Torta", sabor, fechaEntrega, estado, cliente);
        this.porciones = porciones;
        this.relleno = relleno;
    }


    @Override
    public int calcularPrecio() {
        int precio = porciones * PRECIO_POR_PORCION;
        if (relleno.equals("Frambuesa-Crema") || relleno.equals("Ganache de Chocolate")) {
            precio = precio + RECARGO_RELLENO;
        }
        precio = precio + VALOR_MANUFACTURA;
        return precio;
    }


    @Override
    public String generarResumenEtiqueta() {
        return "Código: " + getCodigo() + "\n" +
               "Tipo: " + getTipo() + "\n" +
               "Sabor: " + getSabor() + "\n" +
               "Porciones: " + porciones + "\n" +
               "Relleno: " + relleno;
    }



    public int getPorciones() {
        return porciones;
    }

    public void setPorciones(int porciones) {
        this.porciones = porciones;
    }

    public String getRelleno() {
        return relleno;
    }

    public void setRelleno(String relleno) {
        this.relleno = relleno;
    }
}
