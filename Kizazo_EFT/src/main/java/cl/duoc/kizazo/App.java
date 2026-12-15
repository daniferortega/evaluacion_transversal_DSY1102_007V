package cl.duoc.kizazo;

import javafx.application.Application;
import javafx.stage.Stage;

/*
 * Aquí va la explicación del código de abajo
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
