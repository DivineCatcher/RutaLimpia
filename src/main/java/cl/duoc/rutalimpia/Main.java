package cl.duoc.rutalimpia;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/rutalimpia/vista-principal.fxml"));
        Scene escena = new Scene(loader.load());
        escena.getStylesheets().add(getClass().getResource("/cl/duoc/rutalimpia/estilos.css").toExternalForm());

        stage.setTitle("RutaLimpia - Gestión de solicitudes de limpieza");
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}