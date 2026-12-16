package com.example.triplebakeryproject.Controller;

import com.example.triplebakeryproject.Modelo.*;
import com.example.triplebakeryproject.Repository.PedidoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.SQLException;

public class AgregarController {


    @FXML
    private TextField txtCodigo;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private ComboBox<String> cmbSabor;
    @FXML
    private TextField txtFechaEntrega;
    @FXML
    private Label lblCantidad;
    @FXML
    private TextField txtCantidad;
    @FXML
    private ComboBox<String> cmbRelleno;
    @FXML
    private ComboBox<String> cmbCobertura;


    @FXML
    private TextField txtRutCliente;
    @FXML
    private TextField txtNombreCliente;
    @FXML
    private TextField txtTelefono;


    private PedidoRepository pedidoRepository;

    public void setPedidoRepository(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }


    private Pedido pedidoCreado = null;


    public Pedido getPedidoCreado() {
        return pedidoCreado;
    }

    @FXML
    public void initialize() {

        cmbTipo.getItems().addAll("Torta", "Cupcake");
        cmbSabor.getItems().addAll(Pedido.SABORES);
        cmbRelleno.getItems().addAll(Torta.RELLENOS);
        cmbCobertura.getItems().addAll(Cupcake.COBERTURAS);
        cmbRelleno.setDisable(true);
        cmbCobertura.setDisable(true);
    }

    @FXML
    public void onTipoSelected() {
        String selectedTipo = cmbTipo.getValue();
        if (selectedTipo != null) {
            if (selectedTipo.equals("Torta")) {
                cmbRelleno.setDisable(false);
                cmbCobertura.setDisable(true);
                cmbCobertura.setValue(null);
                lblCantidad.setText("Porciones (10 a 100)");
            } else if (selectedTipo.equals("Cupcake")) {
                cmbRelleno.setDisable(true);
                cmbCobertura.setDisable(false);
                cmbRelleno.setValue(null);
                lblCantidad.setText("Unidades (6 a 72)");
            }
        }
    }


    @FXML
    public void buscarCliente() {
        try {
            Cliente cliente = pedidoRepository.buscarCliente(txtRutCliente.getText().trim().toUpperCase());
            if (cliente != null) {
                txtNombreCliente.setText(cliente.getNombre());
                txtTelefono.setText(cliente.getTelefono());
            } else {
                new Alert(Alert.AlertType.INFORMATION, "Cliente no registrado. Complete sus datos.").showAndWait();
            }
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Error en la base de datos: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void agregar() {
        try {

            if (txtCodigo.getText().isBlank() || cmbTipo.getValue() == null || cmbSabor.getValue() == null
                    || txtFechaEntrega.getText().isBlank() || txtCantidad.getText().isBlank()
                    || txtRutCliente.getText().isBlank() || txtNombreCliente.getText().isBlank()
                    || txtTelefono.getText().isBlank()) {
                new Alert(Alert.AlertType.WARNING, "Complete todos los campos").showAndWait();
                return;
            }


            Cliente cliente = new Cliente(
                    txtRutCliente.getText().trim().toUpperCase(),
                    txtNombreCliente.getText().trim(),
                    txtTelefono.getText().trim());

            String codigo = txtCodigo.getText().trim();
            String fechaEntrega = txtFechaEntrega.getText().trim();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());

            if (cmbTipo.getValue().equals("Torta")) {
                if (cmbRelleno.getValue() == null) {
                    new Alert(Alert.AlertType.WARNING, "Seleccione el tipo de relleno").showAndWait();
                    return;
                }
                Torta torta = new Torta(codigo, cmbSabor.getValue(), fechaEntrega,
                        cliente, cantidad, cmbRelleno.getValue());
                pedidoRepository.agregarPedido(torta);
                pedidoCreado = torta;
            } else if (cmbTipo.getValue().equals("Cupcake")) {
                if (cmbCobertura.getValue() == null) {
                    new Alert(Alert.AlertType.WARNING, "Seleccione el tipo de cobertura").showAndWait();
                    return;
                }
                Cupcake cupcake = new Cupcake(codigo, cmbSabor.getValue(), fechaEntrega,
                        cliente, cantidad, cmbCobertura.getValue());
                pedidoRepository.agregarPedido(cupcake);
                pedidoCreado = cupcake;
            }

            new Alert(Alert.AlertType.INFORMATION, "Pedido registrado correctamente").showAndWait();
            cerrarVentana();
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "La cantidad debe ser un número entero").showAndWait();
        } catch (IllegalArgumentException e) {

            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Error en la base de datos: " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void cancelar() {
        cerrarVentana();
    }


    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}
