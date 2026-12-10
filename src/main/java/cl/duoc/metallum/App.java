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

/**
 * Clase principal de la aplicación JavaFX Metallum.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        EmpresaDAO empresaDAO = new EmpresaJdbcDAO();
        MaquinariaDAO maquinariaDAO = new MaquinariaJdbcDAO();
        MetallumRepository repository = new MetallumRepository(empresaDAO, maquinariaDAO);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/metallum/view/main-view.fxml"));
        Parent root = loader.load();

        MainController controller = loader.getController();
        controller.setRepository(repository);

        Scene scene = new Scene(root);
        stage.setTitle("Metallum — Plataforma Integral de Gestión Minera");
        stage.setScene(scene);
        stage.setMinWidth(1080);
        stage.setMinHeight(660);
        stage.show();
    }
}