package cl.duoc.kizazo;

import javafx.application.Application;

/**
 * Punto de entrada de la aplicación.
 * Se usa una clase separada para evitar problemas con el sistema de módulos de JavaFX
 * (el proyecto no usa module-info.java).
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
