package cl.duoc.rutalimpia.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class VistaController {
    @FXML private TextField txtEntrada;
    @FXML private Label lblResultado;

    @FXML
    private void onGuardarClick() {
        String texto = txtEntrada.getText().trim();
        lblResultado.setText(texto.isEmpty() ? "Por favor ingresa un dato." : "Guardado: " + texto);
    }
}
