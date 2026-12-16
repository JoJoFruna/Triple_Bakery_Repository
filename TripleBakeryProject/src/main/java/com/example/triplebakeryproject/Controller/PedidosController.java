package com.example.triplebakeryproject.Controller;

import com.example.triplebakeryproject.DAO.PersistenciaException;
import com.example.triplebakeryproject.Modelo.Cupcake;
import com.example.triplebakeryproject.Modelo.Pedido;
import com.example.triplebakeryproject.Modelo.Torta;
import com.example.triplebakeryproject.Repository.PedidoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PedidosController {


    private PedidoRepository pedidoRepository;

    public void setPedidoRepository(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
        recargarTabla();
    }


    @FXML
    private TableColumn<Pedido, String> colCodigo;
    @FXML
    private TableColumn<Pedido, String> colTipo;
    @FXML
    private TableColumn<Pedido, String> colSabor;
    @FXML
    private TableColumn<Pedido, String> colCliente;
    @FXML
    private TableColumn<Pedido, String> colFecha;
    @FXML
    private TableColumn<Pedido, String> colEstado;
    @FXML
    private TableColumn<Pedido, String> colDetalle;
    @FXML
    private TableColumn<Pedido, String> colPrecio;

    @FXML
    private TextField txtFiltro;
    @FXML
    private TextField txtNuevaFecha;


    @FXML
    private TableView<Pedido> tabla;


    private final ObservableList<Pedido> pedidos = FXCollections.observableArrayList();


    private FilteredList<Pedido> filtrados;


    public void initialize() {


        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colSabor.setCellValueFactory(new PropertyValueFactory<>("sabor"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaEntrega"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));


        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCliente().getNombre()
        ));


        colDetalle.setCellValueFactory(cell ->
                {
                    if (cell.getValue().getTipo().equals("Torta")) {
                        Torta torta = (Torta) cell.getValue();
                        return new SimpleStringProperty(torta.getPorciones() + " porciones - " + torta.getRelleno());
                    } else {
                        Cupcake cupcake = (Cupcake) cell.getValue();
                        return new SimpleStringProperty(cupcake.getUnidades() + " unidades - " + cupcake.getCobertura());
                    }
                }
        );


        colPrecio.setCellValueFactory(cell -> new SimpleStringProperty(
                "$" + cell.getValue().calcularPrecio()
        ));

        filtrados = new FilteredList<>(pedidos);

        tabla.setItems(filtrados);
    }


    private void recargarTabla() {
        try {
            pedidos.setAll(pedidoRepository.getAllPedidos());
        } catch (PersistenciaException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage() + "\nVerifique que MySQL (XAMPP) esté encendido.").showAndWait();
        }
    }

    @FXML
    public void filtrar() {
        String text = txtFiltro.getText().toLowerCase();
        filtrados.setPredicate(pedido -> pedido.getCodigo().toLowerCase().contains(text)
                || pedido.getCliente().getNombre().toLowerCase().contains(text)
                || pedido.getCliente().getRut().toLowerCase().contains(text)
                || pedido.getTipo().toLowerCase().contains(text)
                || pedido.getEstado().toLowerCase().contains(text));
    }

    @FXML
    public void abrirAgregar() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/triplebakeryproject/Ventana2.fxml"));
        Parent root = loader.load();
        AgregarController agregarController = loader.getController();

        agregarController.setPedidoRepository(pedidoRepository);

        Stage stage = new Stage();
        stage.setTitle("Registrar pedido");
        stage.setScene(new Scene(root));


        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();

        Pedido nuevo = agregarController.getPedidoCreado();
        if (nuevo != null) {
            recargarTabla();
            seleccionarPedido(nuevo.getCodigo());
        }
    }

    @FXML
    public void abrirEditar() throws Exception {
        Pedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            new Alert(Alert.AlertType.WARNING, "Seleccione un pedido de la tabla").showAndWait();
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/triplebakeryproject/Ventana2.fxml"));
        Parent root = loader.load();
        AgregarController agregarController = loader.getController();

        agregarController.setPedidoRepository(pedidoRepository);
        agregarController.setPedidoAEditar(seleccionado);

        Stage stage = new Stage();
        stage.setTitle("Editar pedido");
        stage.setScene(new Scene(root));

        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();

        Pedido editado = agregarController.getPedidoCreado();
        if (editado != null) {
            recargarTabla();
            seleccionarPedido(editado.getCodigo());
        }
    }

    private void seleccionarPedido(String codigo) {
        for (Pedido pedido : tabla.getItems()) {
            if (pedido.getCodigo().equals(codigo)) {
                tabla.getSelectionModel().select(pedido);
                tabla.scrollTo(pedido);
            }
        }
    }

    @FXML
    public void avanzarEstado() {
        Pedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            new Alert(Alert.AlertType.WARNING, "Seleccione un pedido de la tabla").showAndWait();
            return;
        }
        try {
            pedidoRepository.avanzarEstado(seleccionado);
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (PersistenciaException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
        recargarTabla();
    }

    @FXML
    public void cambiarFecha() {
        Pedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            new Alert(Alert.AlertType.WARNING, "Seleccione un pedido de la tabla").showAndWait();
            return;
        }
        try {
            pedidoRepository.cambiarFechaEntrega(seleccionado, txtNuevaFecha.getText().trim());
            new Alert(Alert.AlertType.INFORMATION, "Fecha de entrega actualizada").showAndWait();
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
        } catch (PersistenciaException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
        recargarTabla();
    }

    @FXML
    public void verEtiqueta() {
        Pedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            new Alert(Alert.AlertType.WARNING, "Seleccione un pedido de la tabla").showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, seleccionado.generarResumenEtiqueta());
        alert.setTitle("Etiqueta del pedido");
        alert.setHeaderText("Triple Bakery");
        alert.showAndWait();
    }

    @FXML
    public void eliminar() {
        Pedido seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            new Alert(Alert.AlertType.WARNING, "Seleccione un pedido de la tabla").showAndWait();
            return;
        }
        Alert confirmar = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el pedido " + seleccionado.getCodigo() + "?");
        confirmar.showAndWait();
        if (confirmar.getResult() == ButtonType.OK) {
            try {
                pedidoRepository.eliminarPedido(seleccionado);
                pedidos.remove(seleccionado);
            } catch (IllegalArgumentException e) {
                new Alert(Alert.AlertType.WARNING, e.getMessage()).showAndWait();
            } catch (PersistenciaException e) {
                new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
            }
        }
    }
}
