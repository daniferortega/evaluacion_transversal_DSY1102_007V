package cl.duoc.kizazo;

import java.io.IOException;
import java.net.URL;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Se encarga del cambio de pantallas de la aplicación.
 * Guarda el Stage principal y reemplaza su escena con la vista FXML pedida.
 */
public final class Navegador {

    private static final String RUTA_VISTAS = "/cl/duoc/kizazo/view/";
    private static final double ANCHO = 1100;
    private static final double ALTO = 620;

    private static Stage stage;

    private Navegador() {
    }

    public static void setStage(Stage stagePrincipal) {
        stage = stagePrincipal;
    }

    /**
     * Carga la vista indicada y la muestra en la ventana principal.
     *
     * @param fxml   nombre del archivo FXML (por ejemplo "menu-view.fxml")
     * @param titulo texto que se agrega al título de la ventana
     */
    public static void ir(String fxml, String titulo) {
        if (stage == null) {
            throw new IllegalStateException("La ventana principal no ha sido asignada.");
        }
        URL recurso = Navegador.class.getResource(RUTA_VISTAS + fxml);
        if (recurso == null) {
            throw new IllegalStateException("No se encontró la vista " + fxml);
        }
        try {
            Parent raiz = new FXMLLoader(recurso).load();
            stage.setScene(new Scene(raiz, ANCHO, ALTO));
            stage.setTitle("Taller de Arte Kizazo - " + titulo);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo cargar la vista " + fxml, ex);
        }
    }
}
