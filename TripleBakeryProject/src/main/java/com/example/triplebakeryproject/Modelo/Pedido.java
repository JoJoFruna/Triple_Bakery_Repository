package com.example.triplebakeryproject.Modelo;


public abstract class Pedido implements Etiquetable {


    public static final String[] SABORES = {"Vainilla", "Chocolate", "Red Velvet", "Zanahoria"};

    private String codigo;       // No tiene setter: no se puede modificar una vez registrado (C5)
    private String tipo;         // "Torta" o "Cupcake", lo asigna cada subclase
    private String sabor;
    private String fechaEntrega;  // Formato dd-mm-aaaa, por ejemplo "20-12-2026"
    private String estado;
    private Cliente cliente;

    public Pedido(String codigo, String tipo, String sabor, String fechaEntrega, Cliente cliente) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.sabor = sabor;
        this.fechaEntrega = fechaEntrega;
        this.estado = "Recibido";
        this.cliente = cliente;
    }

    public Pedido(String codigo, String tipo, String sabor, String fechaEntrega, String estado, Cliente cliente) {
        this.codigo = codigo;
        this.tipo = tipo;
        this.sabor = sabor;
        this.fechaEntrega = fechaEntrega;
        this.estado = estado;
        this.cliente = cliente;
    }


    public abstract int calcularPrecio();

    // Avanza al estado siguiente. Retorna true si pudo avanzar y false si ya estaba "Entregado"
    public boolean avanzarEstado() {
        switch (estado) {
            case "Recibido":
                estado = "En preparación";
                return true;
            case "En preparación":
                estado = "Listo para retiro";
                return true;
            case "Listo para retiro":
                estado = "Entregado";
                return true;
            default:
                return false;
        }
    }

    // Getters y setters

    public String getCodigo() {
        return codigo;
    }

    public String getTipo() {
        return tipo;
    }

    public String getSabor() {
        return sabor;
    }

    public void setSabor(String sabor) {
        this.sabor = sabor;
    }

    public String getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(String fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}
