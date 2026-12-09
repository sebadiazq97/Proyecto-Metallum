package cl.duoc.metallum;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Carga la vista principal de Metallum.
 * En Fase 3 inyectará EmpresaJdbcDAO y MaquinariaJdbcDAO en MetallumRepository.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Metallum — Plataforma Integral de Gestión Minera");
        stage.setScene(scene);
        stage.show();
    }
}