package cl.duoc.kizazo;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Aplicación JavaFX del Taller de Arte Kizazo. Carga la vista inicial (menú principal).
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        Navegador.setStage(stage);
        Navegador.ir("menu-view.fxml", "Menú principal");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
