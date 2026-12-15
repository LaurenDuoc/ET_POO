package controller;

import dao.EnvioDAO;
import dao.RemitenteDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.*;

import java.sql.SQLException;
import java.util.List;

public class FormController {

    @FXML private CheckBox chkNuevoRemitente;
    @FXML private ComboBox<Remitente> cmbRemitentes;
    @FXML private TextField txtRutRemitente, txtNombreRemitente, txtTelefonoRemitente;

    @FXML private TextField txtCodigo, txtDescripcion, txtDestinatario, txtCiudadDestino;
    @FXML private ComboBox<String> cmbTipoEnvio, cmbZonaDestino, cmbEstado;

    @FXML private TextField txtHojas;
    @FXML private ComboBox<String> cmbServicioSobre;

    @FXML private TextField txtPesoPaquete;
    @FXML private ComboBox<String> cmbTamanoPaquete;

    @FXML private TextField txtPesoCarga, txtBultosCarga;

    private final EnvioDAO envioDAO = new EnvioDAO();
    private final RemitenteDAO remitenteDAO = new RemitenteDAO();

    private Envio envioEdicion;
    private List<Envio> enviosActuales;

    private static final List<String> ESTADOS_ORDEN = List.of("Admitido", "En bodega", "En ruta", "Entregado");

    @FXML
    public void initialize() {
        cmbTipoEnvio.setItems(FXCollections.observableArrayList("Sobre", "Paquete", "Carga"));
        cmbZonaDestino.setItems(FXCollections.observableArrayList("Local", "Regional", "Nacional"));
        cmbServicioSobre.setItems(FXCollections.observableArrayList("Normal", "Certificado"));
        cmbTamanoPaquete.setItems(FXCollections.observableArrayList("Pequeño", "Mediano", "Grande"));

        cmbTipoEnvio.getSelectionModel().selectFirst();
        cmbZonaDestino.getSelectionModel().selectFirst();
        cmbServicioSobre.getSelectionModel().selectFirst();
        cmbTamanoPaquete.getSelectionModel().selectFirst();

        try {
            cmbRemitentes.setItems(FXCollections.observableArrayList(remitenteDAO.listarTodos()));
            if (!cmbRemitentes.getItems().isEmpty()) {
                cmbRemitentes.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Error al cargar remitentes: " + e.getMessage());
            alert.showAndWait();
        }

        actualizarModoRemitente();
        chkNuevoRemitente.setOnAction(e -> actualizarModoRemitente());

        actualizarCamposPorTipo();
        cmbTipoEnvio.setOnAction(e -> actualizarCamposPorTipo());
    }

    public void inicializarDatos(Envio envioAEditar, List<Envio> enviosActuales) {
        this.envioEdicion = envioAEditar;
        this.enviosActuales = enviosActuales;

        if (envioAEditar == null) {
            cmbEstado.setItems(FXCollections.observableArrayList("Admitido"));
            cmbEstado.getSelectionModel().selectFirst();
            cmbEstado.setDisable(true);
        } else {
            txtCodigo.setText(envioAEditar.getCodigoSeguimiento());
            txtCodigo.setDisable(true);

            cmbTipoEnvio.setValue(envioAEditar.getTipoEnvio());
            cmbTipoEnvio.setDisable(true);
            actualizarCamposPorTipo();

            chkNuevoRemitente.setSelected(false);
            chkNuevoRemitente.setDisable(true);
            cmbRemitentes.setValue(envioAEditar.getRemitente());
            cmbRemitentes.setDisable(true);
            actualizarModoRemitente();

            txtDescripcion.setText(envioAEditar.getDescripcionContenido());
            txtDestinatario.setText(envioAEditar.getDestinatario());
            txtCiudadDestino.setText(envioAEditar.getCiudadDestino());
            cmbZonaDestino.setValue(envioAEditar.getZonaDestino());

            int idxActual = ESTADOS_ORDEN.indexOf(envioAEditar.getEstado());
            if (idxActual >= 0 && idxActual < ESTADOS_ORDEN.size() - 1) {
                cmbEstado.setItems(FXCollections.observableArrayList(
                        ESTADOS_ORDEN.get(idxActual),
                        ESTADOS_ORDEN.get(idxActual + 1)
                ));
            } else {
                cmbEstado.setItems(FXCollections.observableArrayList(envioAEditar.getEstado()));
            }
            cmbEstado.setValue(envioAEditar.getEstado());
            cmbEstado.setDisable(false);

            if (envioAEditar instanceof Sobre) {
                Sobre s = (Sobre) envioAEditar;
                txtHojas.setText(String.valueOf(s.getCantidadHojas()));
                cmbServicioSobre.setValue(s.getServicio());
            } else if (envioAEditar instanceof Paquete) {
                Paquete p = (Paquete) envioAEditar;
                txtPesoPaquete.setText(String.valueOf(p.getPesoKg()));
                cmbTamanoPaquete.setValue(p.getTamano());
            } else if (envioAEditar instanceof Carga) {
                Carga c = (Carga) envioAEditar;
                txtPesoCarga.setText(String.valueOf(c.getPesoKg()));
                txtBultosCarga.setText(String.valueOf(c.getCantidadBultos()));
            }
        }
    }

    private void actualizarModoRemitente() {
        boolean esNuevo = chkNuevoRemitente.isSelected();
        cmbRemitentes.setDisable(esNuevo || envioEdicion != null);
        txtRutRemitente.setDisable(!esNuevo);
        txtNombreRemitente.setDisable(!esNuevo);
        txtTelefonoRemitente.setDisable(!esNuevo);
    }

    private void actualizarCamposPorTipo() {
        String tipo = cmbTipoEnvio.getValue();
        boolean esSobre = "Sobre".equals(tipo);
        boolean esPaquete = "Paquete".equals(tipo);
        boolean esCarga = "Carga".equals(tipo);

        txtHojas.setDisable(!esSobre);
        cmbServicioSobre.setDisable(!esSobre);

        txtPesoPaquete.setDisable(!esPaquete);
        cmbTamanoPaquete.setDisable(!esPaquete);

        txtPesoCarga.setDisable(!esCarga);
        txtBultosCarga.setDisable(!esCarga);
    }

    @FXML
    private void handleGuardar() {
        try {
            Remitente remitente;
            if (envioEdicion != null) {
                remitente = envioEdicion.getRemitente();
            } else if (chkNuevoRemitente.isSelected()) {
                remitente = new Remitente(
                        txtRutRemitente.getText(),
                        txtNombreRemitente.getText(),
                        txtTelefonoRemitente.getText()
                );
                if (remitenteDAO.buscarPorRut(remitente.getRut()) != null) {
                    throw new IllegalArgumentException("Ya existe un remitente registrado con el RUT " + remitente.getRut() + ".");
                }
            } else {
                remitente = cmbRemitentes.getValue();
                if (remitente == null) {
                    throw new IllegalArgumentException("Debes seleccionar un remitente o marcar la opción para crear uno nuevo.");
                }
            }

            String codigo = txtCodigo.getText().trim().toUpperCase();
            String tipo = cmbTipoEnvio.getValue();
            String descripcion = txtDescripcion.getText();
            String destinatario = txtDestinatario.getText();
            String ciudad = txtCiudadDestino.getText();
            String zona = cmbZonaDestino.getValue();
            String estado = cmbEstado.getValue();

            if (envioEdicion == null) {
                if (envioDAO.buscarPorCodigo(codigo) != null) {
                    throw new IllegalArgumentException("El código de seguimiento " + codigo + " ya está registrado.");
                }

                int enviosDelRemitente = 0;
                int activosDelTipo = 0;
                for (Envio e : enviosActuales) {
                    if (e.getRemitente().getRut().equalsIgnoreCase(remitente.getRut())) {
                        enviosDelRemitente++;
                    }
                    if (!"Entregado".equalsIgnoreCase(e.getEstado()) && e.getTipoEnvio().equalsIgnoreCase(tipo)) {
                        activosDelTipo++;
                    }
                }

                if (enviosDelRemitente >= 5) {
                    throw new IllegalArgumentException("Regla RN2: El remitente " + remitente.getNombreCompleto() + " ya alcanzó el máximo de 5 envíos.");
                }

                int limiteBodega = "Sobre".equals(tipo) ? 10 : ("Paquete".equals(tipo) ? 6 : 3);
                if (activosDelTipo >= limiteBodega) {
                    throw new IllegalArgumentException("Regla RN3: Bodega llena para " + tipo + " (máximo " + limiteBodega + " envíos no entregados).");
                }
            }

            Envio envioConstruido;
            if ("Sobre".equals(tipo)) {
                int hojas = parseEntero(txtHojas.getText(), "cantidad de hojas");
                envioConstruido = new Sobre(codigo, descripcion, destinatario, ciudad, zona, estado, remitente, hojas, cmbServicioSobre.getValue());
            } else if ("Paquete".equals(tipo)) {
                int peso = parseEntero(txtPesoPaquete.getText(), "peso del paquete");
                envioConstruido = new Paquete(codigo, descripcion, destinatario, ciudad, zona, estado, remitente, peso, cmbTamanoPaquete.getValue());
            } else {
                int peso = parseEntero(txtPesoCarga.getText(), "peso de la carga");
                int bultos = parseEntero(txtBultosCarga.getText(), "cantidad de bultos");
                envioConstruido = new Carga(codigo, descripcion, destinatario, ciudad, zona, estado, remitente, peso, bultos);
            }

            if (envioEdicion == null) {
                if (chkNuevoRemitente.isSelected() && !remitenteDAO.insertar(remitente)) {
                    throw new IllegalArgumentException("No se pudo guardar el nuevo remitente en la base de datos.");
                }
                if (!envioDAO.insertar(envioConstruido)) {
                    throw new IllegalArgumentException("No se pudo guardar el envío en la base de datos.");
                }
            } else {
                if (!envioDAO.actualizar(envioConstruido)) {
                    throw new IllegalArgumentException("No se pudo actualizar el envío en la base de datos.");
                }
            }

            cerrarVentana();
        } catch (IllegalArgumentException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de validación");
            alert.setHeaderText(null);
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        } catch (SQLException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error de Base de Datos");
            alert.setHeaderText(null);
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        }
    }

    private int parseEntero(String valor, String nombreCampo) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un número entero válido.");
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}
