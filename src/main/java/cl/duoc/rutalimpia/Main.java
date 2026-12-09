package cl.duoc.rutalimpia;

import cl.duoc.rutalimpia.controller.PrincipalController;
import cl.duoc.rutalimpia.dao.ContratanteDAO;
import cl.duoc.rutalimpia.dao.OrdenLimpiezaDAO;
import cl.duoc.rutalimpia.repository.OrdenRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/rutalimpia/vista-principal.fxml"));
        Parent raiz = loader.load();

        OrdenRepository repository = new OrdenRepository(new OrdenLimpiezaDAO(), new ContratanteDAO());
        PrincipalController controlador = loader.getController();
        controlador.setRepository(repository);

        Scene escena = new Scene(raiz);
        escena.getStylesheets().add(getClass().getResource("/cl/duoc/rutalimpia/estilos.css").toExternalForm());

        stage.setTitle("RutaLimpia - Gestión de solicitudes de limpieza");
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}