package cl.duoc.metallum;

import cl.duoc.metallum.controller.MainController;
import cl.duoc.metallum.dao.EmpresaDAO;
import cl.duoc.metallum.dao.EmpresaJdbcDAO;
import cl.duoc.metallum.dao.MaquinariaDAO;
import cl.duoc.metallum.dao.MaquinariaJdbcDAO;
import cl.duoc.metallum.repository.MetallumRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Clase principal de la aplicación JavaFX Metallum.
 * Ensambla la capa de persistencia JDBC, el repositorio y la vista principal.
 */
public class App extends Application {

    private static final String RUTA_MAIN_VIEW = "/cl/duoc/metallum/view/main-view.fxml";

    @Override
    public void start(Stage stage) throws IOException {
        EmpresaDAO empresaDAO = new EmpresaJdbcDAO();
        MaquinariaDAO maquinariaDAO = new MaquinariaJdbcDAO();
        MetallumRepository repository = new MetallumRepository(empresaDAO, maquinariaDAO);

        URL fxmlUrl = getClass().getResource(RUTA_MAIN_VIEW);
        if (fxmlUrl == null) {
            throw new IllegalStateException("No se encontró el archivo FXML principal: " + RUTA_MAIN_VIEW);
        }

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        MainController controller = loader.getController();
        if (controller == null) {
            throw new IllegalStateException("No se pudo inicializar MainController desde " + RUTA_MAIN_VIEW);
        }
        controller.setRepository(repository);

        Scene scene = new Scene(root);
        stage.setTitle("Metallum — Plataforma Integral de Gestión Minera");
        stage.setScene(scene);
        stage.setMinWidth(1080);
        stage.setMinHeight(660);
        stage.show();
    }
}