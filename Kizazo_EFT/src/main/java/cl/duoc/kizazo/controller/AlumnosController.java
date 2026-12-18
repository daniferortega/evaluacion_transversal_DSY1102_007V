package cl.duoc.kizazo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import cl.duoc.kizazo.Navegador;
import cl.duoc.kizazo.dao.PersistenciaException;
import cl.duoc.kizazo.model.Alumno;
import cl.duoc.kizazo.model.Clase;
import cl.duoc.kizazo.repository.ReglaNegocioException;
import cl.duoc.kizazo.repository.TallerRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/*
 * Controlador de la vista de alumnos (alumnos-view.fxml).
 * Conecta el formulario y la tabla con TallerRepository para registrar, editar,
 * eliminar y listar alumnos. Construye el objeto Alumno con los datos del
 * formulario (la validación la hace el propio modelo) y muestra mensajes de
 * éxito o error según las excepciones recibidas (IllegalArgumentException,
 * ReglaNegocioException o PersistenciaException).
 * El atributo enEdicion indica si se está registrando (null) o editando un alumno.
 */
public class AlumnosController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Alumno> tablaAlumnos;
    @FXML private TableColumn<Alumno, String> colRut;
    @FXML private TableColumn<Alumno, String> colNombre;
    @FXML private TableColumn<Alumno, String> colTelefono;
    @FXML private TableColumn<Alumno, String> colClase;

    @FXML private Label lblMensaje;

    private final TallerRepository repositorio = TallerRepository.getInstance();

    /** null = registrando; distinto de null = editando ese alumno. */
    private Alumno enEdicion;

    /** Clases en que está inscrito cada alumno, por RUT (para la columna "Clase"). */
    private Map<String, List<Clase>> clasesPorAlumno = new HashMap<>();

    @FXML
    private void initialize() {
        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRut()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelefono()));
        colClase.setCellValueFactory(d -> new SimpleStringProperty(textoClases(d.getValue())));
        cargarTabla();
    }

    @FXML
    private void registrar() {
        try {
            Alumno alumno = crearDesdeFormulario();
            boolean esNuevo = enEdicion == null;
            repositorio.guardarAlumno(alumno, esNuevo);
            cargarTabla();
            limpiarFormulario();
            mostrarExito(esNuevo ? "Alumno registrado correctamente." : "Alumno actualizado correctamente.");
        } catch (IllegalArgumentException | ReglaNegocioException ex) {
            mostrarError(ex.getMessage());
        } catch (PersistenciaException ex) {
            mostrarError(detalleError(ex));
        }
    }

    @FXML
    private void editar() {
        Alumno seleccionado = tablaAlumnos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarInfo("Selecciona un alumno de la tabla para editarlo.");
            return;
        }
        enEdicion = seleccionado;
        txtRut.setText(seleccionado.getRut());
        txtRut.setDisable(true);
        txtNombre.setText(seleccionado.getNombreCompleto());
        txtTelefono.setText(seleccionado.getTelefono());
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarInfo("Editando al alumno " + seleccionado.getNombreCompleto() + ".");
    }

    @FXML
    private void cancelarEdicion() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void eliminar() {
        Alumno seleccionado = tablaAlumnos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarInfo("Selecciona un alumno de la tabla para eliminarlo.");
            return;
        }
        if (!confirmar("¿Eliminar al alumno " + seleccionado + "?")) {
            return;
        }
        try {
            repositorio.eliminarAlumno(seleccionado.getRut());
            if (seleccionado.equals(enEdicion)) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Alumno eliminado.");
        } catch (ReglaNegocioException ex) {
            mostrarError(ex.getMessage());
        } catch (PersistenciaException ex) {
            mostrarError(detalleError(ex));
        }
    }

    @FXML
    private void volverAlMenu() {
        Navegador.ir("menu-view.fxml", "Menú principal");
    }

    private Alumno crearDesdeFormulario() {
        return new Alumno(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
    }

    private void limpiarFormulario() {
        enEdicion = null;
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtTelefono.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        tablaAlumnos.getSelectionModel().clearSelection();
    }

    /** Clases del alumno separadas por coma, o "Sin clase" si no está inscrito en ninguna. */
    private String textoClases(Alumno alumno) {
        List<Clase> clases = clasesPorAlumno.get(alumno.getRut());
        if (clases == null || clases.isEmpty()) {
            return "Sin clase";
        }
        return clases.stream().map(Clase::toString).collect(Collectors.joining(", "));
    }

    private void cargarTabla() {
        try {
            clasesPorAlumno = repositorio.clasesPorAlumno();
            tablaAlumnos.setItems(FXCollections.observableArrayList(repositorio.listarAlumnos()));
        } catch (PersistenciaException ex) {
            clasesPorAlumno = new HashMap<>();
            tablaAlumnos.getItems().clear();
            mostrarError(detalleError(ex));
        }
    }

    private boolean confirmar(String pregunta) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, pregunta, ButtonType.YES, ButtonType.NO);
        alerta.setHeaderText(null);
        alerta.setTitle("Confirmar");
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.YES;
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
