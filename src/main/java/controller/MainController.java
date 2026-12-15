package controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import model.Envio;

import java.awt.*;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    @FXML private TableView<Envio> tablaEnvios;
    @FXML private TableColumn<Envio, String> colCodigo, colTipo, colRemitente, colZona, colEstado;
    @FXML private TableColumn<Envio, Number> colCosto;

    @FXML private Label lblTotalEnvios, lblSumaCostos, lblPesoTotal;

}
