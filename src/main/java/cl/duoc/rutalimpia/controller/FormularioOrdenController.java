package cl.duoc.rutalimpia.controller;

import cl.duoc.rutalimpia.exception.EntidadDuplicadaException;
import cl.duoc.rutalimpia.exception.RutaLimpiaException;
import cl.duoc.rutalimpia.exception.ValidacionException;
import cl.duoc.rutalimpia.model.Contratante;
import cl.duoc.rutalimpia.model.LimpiezaTapices;
import cl.duoc.rutalimpia.model.LimpiezaVidrios;
import cl.duoc.rutalimpia.model.OrdenLimpieza;
import cl.duoc.rutalimpia.repository.OrdenRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioOrdenController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtVisitas;
    @FXML private ComboBox<String> cboEstado;

    @FXML private ComboBox<Contratante> cboContratante;
    @FXML private CheckBox chkNuevoContratante;
    @FXML private TextField txtCodigoContratante;
    @FXML private TextField txtNombreContratante;
    @FXML private TextField txtCorreoContratante;

    @FXML private ComboBox<String> cboTipo;
    @FXML private TextField txtMetros;
    @FXML private ComboBox<String> cboAcceso;
    @FXML private ComboBox<String> cboMaterial;
    @FXML private ComboBox<String> cboTratamiento;

    private OrdenRepository repository;
    private OrdenLimpieza ordenEditada;
    private boolean guardado = false;

    @FXML
    private void initialize() {
        cboTipo.getItems().setAll("Vidrios", "Tapices");
        cboAcceso.getItems().setAll("normal", "especial");
        cboMaterial.getItems().setAll("tela", "cuero");
        cboTratamiento.getItems().setAll("normal", "profundo");
        cboEstado.getItems().setAll("Pendiente", "En proceso", "Finalizada");
        cboEstado.setValue("Pendiente");

        cboTipo.valueProperty().addListener((observable, anterior, nuevo) -> actualizarCamposPorTipo());
        chkNuevoContratante.selectedProperty().addListener((observable, anterior, nuevo) -> actualizarCamposContratante());

        actualizarCamposPorTipo();
        actualizarCamposContratante();
    }

    public void inicializar(OrdenRepository repository, OrdenLimpieza orden) {
        this.repository = repository;
        this.ordenEditada = orden;

        try {
            cboContratante.getItems().setAll(repository.listarContratantes());
        } catch (RutaLimpiaException e) {
            mostrarError("No se pudieron cargar los contratantes", e.getMessage());
        }

        if (orden == null) {
            cboEstado.setDisable(true);
        } else {
            precargarOrden(orden);
        }
    }

    private void precargarOrden(OrdenLimpieza orden) {
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(orden.getDescripcion());
        txtVisitas.setText(String.valueOf(orden.getCantidadVisitas()));
        cboEstado.setValue(orden.getEstado());
        cboContratante.setValue(orden.getContratante());

        if (orden instanceof LimpiezaVidrios vidrios) {
            cboTipo.setValue("Vidrios");
            txtMetros.setText(String.valueOf(vidrios.getMetrosCuadrados()));
            cboAcceso.setValue(vidrios.getAcceso());
        } else if (orden instanceof LimpiezaTapices tapices) {
            cboTipo.setValue("Tapices");
            cboMaterial.setValue(tapices.getMaterial());
            cboTratamiento.setValue(tapices.getTratamiento());
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esVidrios = "Vidrios".equals(cboTipo.getValue());
        boolean esTapices = "Tapices".equals(cboTipo.getValue());
        txtMetros.setDisable(!esVidrios);
        cboAcceso.setDisable(!esVidrios);
        cboMaterial.setDisable(!esTapices);
        cboTratamiento.setDisable(!esTapices);
    }

    private void actualizarCamposContratante() {
        boolean esNuevo = chkNuevoContratante.isSelected();
        cboContratante.setDisable(esNuevo);
        txtCodigoContratante.setDisable(!esNuevo);
        txtNombreContratante.setDisable(!esNuevo);
        txtCorreoContratante.setDisable(!esNuevo);
    }

    @FXML
    private void onGuardar() {
        try {
            OrdenLimpieza orden = construirOrden();

            if (ordenEditada == null) {
                repository.registrarOrden(orden);
            } else {
                orden.setEstado(cboEstado.getValue());
                repository.actualizarOrden(orden, ordenEditada.getContratante());
            }

            guardado = true;
            cerrarVentana();

        } catch (ValidacionException e) {
            mostrarError("Datos inválidos", e.getMessage());
        } catch (EntidadDuplicadaException e) {
            mostrarError("Registro duplicado", e.getMessage());
        } catch (RutaLimpiaException e) {
            mostrarError("No se pudo guardar la orden", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private OrdenLimpieza construirOrden() throws RutaLimpiaException {
        String tipo = cboTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Selecciona el tipo de limpieza.");
        }

        String codigo = (ordenEditada == null) ? txtCodigo.getText() : ordenEditada.getCodigo();
        String descripcion = txtDescripcion.getText();
        int visitas = leerEntero(txtVisitas.getText(), "Cantidad de visitas");
        Contratante contratante = obtenerContratante();

        if (tipo.equals("Vidrios")) {
            int metros = leerEntero(txtMetros.getText(), "Metros cuadrados");
            return new LimpiezaVidrios(codigo, descripcion, visitas, contratante, metros, cboAcceso.getValue());
        } else {
            return new LimpiezaTapices(codigo, descripcion, visitas, contratante,
                    cboMaterial.getValue(), cboTratamiento.getValue());
        }
    }

    private Contratante obtenerContratante() throws RutaLimpiaException {
        if (chkNuevoContratante.isSelected()) {
            Contratante nuevo = new Contratante(
                    txtCodigoContratante.getText(),
                    txtNombreContratante.getText(),
                    txtCorreoContratante.getText());
            if (cboContratante.getItems().contains(nuevo)) {
                throw new EntidadDuplicadaException("Ya existe un contratante con el código "
                        + nuevo.getCodigo() + ". Selecciónalo de la lista.");
            }
            return nuevo;
        }

        Contratante seleccionado = cboContratante.getValue();
        if (seleccionado == null) {
            throw new ValidacionException("Selecciona un contratante o marca 'Nuevo contratante'.");
        }
        return seleccionado;
    }

    private int leerEntero(String texto, String nombreCampo) throws ValidacionException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new ValidacionException("El campo '" + nombreCampo + "' debe ser un número entero.");
        }
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }

    public boolean isGuardado() {
        return guardado;
    }
}