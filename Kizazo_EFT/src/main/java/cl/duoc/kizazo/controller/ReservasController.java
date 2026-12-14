package cl.duoc.kizazo.controller;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import cl.duoc.kizazo.Navegador;
import cl.duoc.kizazo.dao.PersistenciaException;
import cl.duoc.kizazo.model.Alumno;
import cl.duoc.kizazo.model.Clase;
import cl.duoc.kizazo.model.EstadoReserva;
import cl.duoc.kizazo.model.Reserva;
import cl.duoc.kizazo.repository.ReglaNegocioException;
import cl.duoc.kizazo.repository.TallerRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Controlador de la pantalla de reservas (CRUD). Solo se comunica con TallerRepository.
 */
public class ReservasController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    @FXML private ComboBox<Alumno> cbAlumno;
    @FXML private ComboBox<Clase> cbClase;
    @FXML private ComboBox<EstadoReserva> cbEstado;
    @FXML private Label lblInfoClase;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Reserva> tablaReservas;
    @FXML private TableColumn<Reserva, Integer> colId;
    @FXML private TableColumn<Reserva, String> colAlumno;
    @FXML private TableColumn<Reserva, String> colClase;
    @FXML private TableColumn<Reserva, String> colProfesor;
    @FXML private TableColumn<Reserva, String> colTipo;
    @FXML private TableColumn<Reserva, String> colFecha;
    @FXML private TableColumn<Reserva, String> colHorario;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private TableColumn<Reserva, String> colCostoTotal;

    @FXML private Label lblMensaje;

    private final TallerRepository repositorio = TallerRepository.getInstance();

    /** null = registrando; distinto de null = editando esa reserva. */
    private Reserva enEdicion;

    private Map<String, Integer> cuposPorClase = new HashMap<>();

    @FXML
    private void initialize() {
        cbEstado.setItems(FXCollections.observableArrayList(EstadoReserva.values()));
        cbEstado.setValue(EstadoReserva.RESERVADA_SIN_PAGAR);
        cbClase.valueProperty().addListener((obs, anterior, nueva) -> actualizarInfoClase());

        colId.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getId()));
        colAlumno.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAlumno().getNombreCompleto()));
        colClase.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClase().toString()));
        colProfesor.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getClase().getProfesor().getNombreCompleto()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClase().getTipo()));
        colFecha.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getClase().getFecha().format(FORMATO_FECHA)));
        colHorario.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getClase().getBloqueHorario().getEtiqueta()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getEtiqueta()));
        colCostoTotal.setCellValueFactory(d -> new SimpleStringProperty(formatearCosto(d.getValue().getCostoTotal())));

        cargarCombos();
        cargarTabla();
        actualizarInfoClase();
    }

    @FXML
    private void registrar() {
        try {
            Reserva reserva = crearDesdeFormulario();
            boolean esNueva = enEdicion == null;
            repositorio.guardarReserva(reserva, esNueva);
            cargarTabla();
            limpiarFormulario();
            mostrarExito(esNueva ? "Reserva registrada correctamente." : "Reserva actualizada correctamente.");
        } catch (IllegalArgumentException | ReglaNegocioException ex) {
            mostrarError(ex.getMessage());
        } catch (PersistenciaException ex) {
            mostrarError(detalleError(ex));
        }
    }

    @FXML
    private void editar() {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarInfo("Selecciona una reserva de la tabla para editarla.");
            return;
        }
        enEdicion = seleccionada;
        cbAlumno.setValue(seleccionada.getAlumno());
        cbClase.setValue(seleccionada.getClase());
        cbEstado.setValue(seleccionada.getEstado());
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        mostrarInfo("Editando la reserva N.º " + seleccionada.getId() + ".");
    }

    @FXML
    private void cancelarEdicion() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void eliminar() {
        Reserva seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarInfo("Selecciona una reserva de la tabla para eliminarla.");
            return;
        }
        if (!confirmar("¿Eliminar la reserva N.º " + seleccionada.getId() + " de "
                + seleccionada.getAlumno().getNombreCompleto() + "?")) {
            return;
        }
        try {
            repositorio.eliminarReserva(seleccionada.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Reserva eliminada.");
        } catch (PersistenciaException ex) {
            mostrarError(detalleError(ex));
        }
    }

    @FXML
    private void volverAlMenu() {
        Navegador.ir("menu-view.fxml", "Menú principal");
    }

    private Reserva crearDesdeFormulario() {
        if (enEdicion == null) {
            return new Reserva(cbAlumno.getValue(), cbClase.getValue(), cbEstado.getValue());
        }
        return new Reserva(enEdicion.getId(), cbAlumno.getValue(), cbClase.getValue(), cbEstado.getValue(),
                enEdicion.getFechaRegistro());
    }

    /** Muestra los cupos disponibles y el costo total de la clase elegida. */
    private void actualizarInfoClase() {
        Clase clase = cbClase.getValue();
        if (clase == null) {
            lblInfoClase.setText("Selecciona una clase para ver sus cupos y su costo.");
            return;
        }
        int ocupados = cuposPorClase.getOrDefault(clase.getIdClase(), 0);
        int disponibles = Math.max(0, TallerRepository.CUPO_MAXIMO - ocupados);
        lblInfoClase.setText("Cupos disponibles: " + disponibles + " de " + TallerRepository.CUPO_MAXIMO
                + "\nProfesor: " + clase.getProfesor().getNombreCompleto()
                + "\nFecha: " + clase.getFecha().format(FORMATO_FECHA) + " (" + clase.getBloqueHorario() + ")"
                + "\nCosto total: " + formatearCosto(clase.calcularCosto())
                + " (" + clase.getCantidadClases() + " sesión(es) de " + formatearCosto(clase.calcularCostoSesion()) + ")");
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbAlumno.setValue(null);
        cbClase.setValue(null);
        cbEstado.setValue(EstadoReserva.RESERVADA_SIN_PAGAR);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        tablaReservas.getSelectionModel().clearSelection();
        actualizarInfoClase();
    }

    private void cargarCombos() {
        try {
            cbAlumno.setItems(FXCollections.observableArrayList(repositorio.listarAlumnos()));
            cbClase.setItems(FXCollections.observableArrayList(repositorio.listarClases()));
        } catch (PersistenciaException ex) {
            cbAlumno.getItems().clear();
            cbClase.getItems().clear();
            mostrarError(detalleError(ex));
        }
    }

    private void cargarTabla() {
        try {
            cuposPorClase = repositorio.contarCuposPorClase();
            tablaReservas.setItems(FXCollections.observableArrayList(repositorio.listarReservas()));
        } catch (PersistenciaException ex) {
            cuposPorClase = new HashMap<>();
            tablaReservas.getItems().clear();
            mostrarError(detalleError(ex));
        }
    }

    private String formatearCosto(double valor) {
        return String.format(LOCALE_CL, "$%,.0f", valor);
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
