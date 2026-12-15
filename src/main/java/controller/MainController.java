package controller;

import dao.EnvioDAO;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableArray;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import model.Envio;

import java.awt.*;
import java.util.List;
import java.util.Locale;

public class MainController {

    @FXML
    private javafx.scene.control.TextField txtBuscar;
    @FXML
    private ComboBox<String> cmbFiltroTipo;

    @FXML
    private TableView<Envio> tablaEnvios;
    @FXML
    private TableColumn<Envio, String> colCodigo, colTipo, colRemitente, colZona, colEstado;
    @FXML
    private TableColumn<Envio, Number> colCosto;

    @FXML
    private Label lblTotalEnvios, lblSumaCostos, lblPesoTotal;

    private final EnvioDAO envioDAO = new EnvioDAO();
    private final ObservableList<Envio> listaEnvios = FXCollections.observableArrayList();
    private FilteredList<Envio> enviosFiltrados;

    @FXML
    public void initialize() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Sobre", "Paquete", "Carga"));
        cmbFiltroTipo.getSelectionModel().selectFirst();

        configurarTabla();
        cargarDatos();

        enviosFiltrados = new FilteredList<>(listaEnvios, p -> true);
        tablaEnvios.setItems(enviosFiltrados);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cmbFiltroTipo.setOnAction(e -> aplicarFiltros());
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoSeguimiento()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoEnvio()));
        colRemitente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRemitente().toString()));
        colZona.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getZonaDestino()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c -> new SimpleIntegerProperty(calcularCostoConDescuento(c.getValue())));

        tablaEnvios.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Envio item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-admitido", "fila-bodega", "fila-ruta", "fila-entregado");
                if (item != null && !empty) {
                    if ("Admitido".equals(item.getEstado())) {
                        getStyleClass().add("fila-admitido");
                    } else if ("En bodega".equals(item.getEstado())) {
                        getStyleClass().add("fila-bodega");
                    } else if ("En ruta".equals(item.getEstado())) {
                        getStyleClass().add("fila-ruta");
                    } else if ("Entregado".equals(item.getEstado())) {
                        getStyleClass().add("fila-entregado");
                    }
                }
            }
        });
    }

    private void cargarDatos() {
        List<Envio> datos = envioDAO.listar();
        listaEnvios.setAll(datos);
        actualizarIndicadores();
        tablaEnvios.refresh();
    }

    private boolean esClienteFrecuente(String rutRemitente) {
        int contador = 0;
        for (Envio e : listaEnvios) {
            if (e.getRemitente().getRut().equalsIgnoreCase(rutRemitente)) {
                contador++;
            }
        }
        return contador >= 3;
    }

    private int calcularCostoConDescuento(Envio envio) {
        boolean frecuente = esClienteFrecuente(envio.getRemitente().getRut());
        return envio.calcularCostoEnvio(frecuente);
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSel = cmbFiltroTipo.getValue();

        enviosFiltrados.setPredicate(envio -> {
            boolean coincideTipo = "Todos".equals(tipoSel) || envio.getTipoEnvio().equalsIgnoreCase(tipoSel);
            if (!coincideTipo) return false;

            if (texto.isEmpty()) return true;
            return envio.getCodigoSeguimiento().toLowerCase().contains(texto) || envio.getRemitente().getRut().toLowerCase().contains(texto) || envio.getRemitente().getNombreCompleto().toLowerCase().contains(texto);
        });
    }

    private void actualizarIndicadores(){
        int totalEnvios = listaEnvios.size();
        int sumaCostos = 0;
        int pesoNoEntregados= 0;

        for (Envio e : listaEnvios) {
            sumaCostos += calcularCostoConDescuento(e);
            if(!("Ent" +
                    "regado").equalsIgnoreCase(e.getEstado()) && e instanceof) {
                pesoNoEntregados += ((pesable) e).getPesoKg();
            }
        }
    }
}