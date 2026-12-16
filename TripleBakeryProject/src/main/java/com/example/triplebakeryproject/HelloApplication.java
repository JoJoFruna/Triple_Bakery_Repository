package com.example.triplebakeryproject;

import com.example.triplebakeryproject.Controller.PedidosController;
import com.example.triplebakeryproject.DAO.ClienteDAOImpl;
import com.example.triplebakeryproject.DAO.PedidoDAOImpl;
import com.example.triplebakeryproject.Repository.PedidoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 900, 600);

        PedidoRepository pedidoRepository = new PedidoRepository(new PedidoDAOImpl(), new ClienteDAOImpl());

        PedidosController controller = fxmlLoader.getController();
        controller.setPedidoRepository(pedidoRepository);

        stage.setTitle("Triple Bakery - Gestión de pedidos");
        stage.setScene(scene);
        stage.show();
    }
}
