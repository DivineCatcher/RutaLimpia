package cl.duoc.rutalimpia.controller;

import cl.duoc.rutalimpia.dao.ContratanteDAO;
import cl.duoc.rutalimpia.dao.OrdenLimpiezaDAO;
import cl.duoc.rutalimpia.exception.RutaLimpiaException;
import cl.duoc.rutalimpia.model.LimpiezaVidrios;
import cl.duoc.rutalimpia.model.OrdenLimpieza;
import cl.duoc.rutalimpia.repository.OrdenRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenLimpieza> tablaOrdenes;
    @FXML private TableColumn<OrdenLimpieza, String> colCodigo;
    @FXML private TableColumn<OrdenLimpieza, String> colTipo;
    @FXML private TableColumn<OrdenLimpieza, String> colContratante;
    @FXML private TableColumn<OrdenLimpieza, String> colEstado;
    @FXML private TableColumn<OrdenLimpieza, String> colValor;
    @FXML private Label lblMensaje;

    private static final NumberFormat FORMATO_PESOS = NumberFormat.getIntegerInstance(Locale.of("es", "CL"));

    private OrdenRepository repository;
    private final ObservableList<OrdenLimpieza> ordenesVisibles = FXCollections.observableArrayList();
    private List<OrdenLimpieza> todasLasOrdenes = new ArrayList<>();

    @FXML
    private void initialize() {
        repository = new OrdenRepository(new OrdenLimpiezaDAO(), new ContratanteDAO());

        colCodigo.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getCodigo()));
        colTipo.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue() instanceof LimpiezaVidrios ? "Vidrios" : "Tapices"));
        colContratante.setCellValueFactory(celda -> new SimpleStringProperty(
                celda.getValue().getContratante().getNombre()));
        colEstado.setCellValueFactory(celda -> new SimpleStringProperty(celda.getValue().getEstado()));
        colValor.setCellValueFactory(celda -> new SimpleStringProperty(
                "$" + FORMATO_PESOS.format(celda.getValue().calcularValor())));

        tablaOrdenes.setItems(ordenesVisibles);

        txtBuscar.textProperty().addListener((observable, textoAnterior, textoNuevo) -> aplicarFiltro());

        cargarOrdenes();
    }

    private void cargarOrdenes() {
        try {
            todasLasOrdenes = repository.listarOrdenes();
            aplicarFiltro();
        } catch (RutaLimpiaException e) {
            todasLasOrdenes = new ArrayList<>();
            ordenesVisibles.clear();
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudieron cargar las órdenes", e.getMessage());
        }
    }

    private void aplicarFiltro() {
        ordenesVisibles.setAll(repository.buscar(todasLasOrdenes, txtBuscar.getText()));
    }

    @FXML
    private void onNuevaOrden() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarOrden() {
        OrdenLimpieza seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Sin selección", "Selecciona una orden de la tabla para editarla.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminarOrden() {
        OrdenLimpieza seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Sin selección", "Selecciona una orden de la tabla para eliminarla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la orden " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada.getCodigo());
                cargarOrdenes();
                lblMensaje.setText("Orden " + seleccionada.getCodigo() + " eliminada.");
            } catch (RutaLimpiaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar la orden", e.getMessage());
            }
        }
    }

    private void abrirFormulario(OrdenLimpieza orden) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/rutalimpia/formulario-orden.fxml"));
            Parent raiz = loader.load();

            FormularioOrdenController controlador = loader.getController();
            controlador.inicializar(repository, orden);

            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(getClass().getResource("/cl/duoc/rutalimpia/estilos.css").toExternalForm());

            Stage ventana = new Stage();
            ventana.setTitle(orden == null ? "Nueva orden de limpieza" : "Editar orden " + orden.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaOrdenes.getScene().getWindow());
            ventana.setScene(escena);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                cargarOrdenes();
                lblMensaje.setText(orden == null ? "Orden registrada correctamente." : "Orden actualizada correctamente.");
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo abrir el formulario", e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}