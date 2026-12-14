package cl.duoc.kizazo.controller;

import cl.duoc.kizazo.Navegador;
import cl.duoc.kizazo.dao.PersistenciaException;
import cl.duoc.kizazo.repository.TallerRepository;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controlador del menú principal. Permite navegar a las demás pantallas
 * y muestra si la conexión con la base de datos está disponible.
 */
public class MenuController {

    @FXML
    private Label lblMensaje;

    private final TallerRepository repositorio = TallerRepository.getInstance();

    @FXML
    private void initialize() {
        mostrarInfo("Conectando a la base de datos...");
        // La prueba se hace en otro hilo para que la ventana no se congele mientras conecta
        Thread hilo = new Thread(() -> {
            try {
                repositorio.probarConexion();
                Platform.runLater(() -> mostrarExito("Conectado a la base de datos"));
            } catch (PersistenciaException ex) {
                String detalle = detalleError(ex);
                Platform.runLater(() -> mostrarError("No se pudo conectar a la base de datos: " + detalle));
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    @FXML
    private void irAClases() {
        Navegador.ir("clases-view.fxml", "Clases");
    }

    @FXML
    private void irAAlumnos() {
        Navegador.ir("alumnos-view.fxml", "Alumnos");
    }

    @FXML
    private void irAReservas() {
        Navegador.ir("reservas-view.fxml", "Reservas");
    }

    private String detalleError(PersistenciaException ex) {
        return ex.getCause() == null ? ex.getMessage() : ex.getMessage() + " (" + ex.getCause().getMessage() + ")";
    }

    private void mostrarExito(String mensaje) {
        pintarMensaje(mensaje, "#d4edda", "#155724");
    }

    private void mostrarInfo(String mensaje) {
        pintarMensaje(mensaje, "#d1ecf1", "#0c5460");
    }

    private void mostrarError(String mensaje) {
        pintarMensaje(mensaje, "#f8d7da", "#721c24");
    }

    private void pintarMensaje(String mensaje, String fondo, String texto) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-background-color: " + fondo + "; -fx-text-fill: " + texto
                + "; -fx-padding: 8; -fx-background-radius: 4;");
    }
}
