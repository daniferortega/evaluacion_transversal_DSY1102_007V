package cl.duoc.kizazo.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import cl.duoc.kizazo.Navegador;
import cl.duoc.kizazo.dao.PersistenciaException;
import cl.duoc.kizazo.model.Animacion;
import cl.duoc.kizazo.model.BloqueHorario;
import cl.duoc.kizazo.model.Clase;
import cl.duoc.kizazo.model.Dibujo;
import cl.duoc.kizazo.model.ModalidadDibujo;
import cl.duoc.kizazo.model.Pintura;
import cl.duoc.kizazo.model.Profesor;
import cl.duoc.kizazo.model.SoportePintura;
import cl.duoc.kizazo.model.TipoPintura;
import cl.duoc.kizazo.repository.ReglaNegocioException;
import cl.duoc.kizazo.repository.TallerRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/**
 * Controlador de la pantalla de clases: registrar, editar, eliminar y listar clases.
 * Solo se comunica con TallerRepository.
 */
public class ClasesController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    /** Profesor de relleno, solo para calcular la vista previa del costo. */
    private static final Profesor PROFESOR_VISTA_PREVIA = new Profesor("11111111-1", "Vista previa");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtIdClase;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<Profesor> cbProfesor;
    @FXML private Spinner<Integer> spCantidad;
    @FXML private Label lblDuracion;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<BloqueHorario> cbBloque;
    @FXML private CheckBox chkExperiencia;

    @FXML private GridPane gridAnimacion;
    @FXML private CheckBox chkLicencia;
    @FXML private CheckBox chkPersonalizada;
    @FXML private CheckBox chkEquipoAnimacion;

    @FXML private GridPane gridPintura;
    @FXML private ComboBox<TipoPintura> cbTipoPintura;
    @FXML private ComboBox<SoportePintura> cbSoporte;
    @FXML private CheckBox chkMaterial;

    @FXML private GridPane gridDibujo;
    @FXML private ComboBox<ModalidadDibujo> cbModalidad;
    @FXML private CheckBox chkEquipoDibujo;

    @FXML private Label lblCostoPreview;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Clase> tablaClases;
    @FXML private TableColumn<Clase, String> colId;
    @FXML private TableColumn<Clase, String> colTipo;
    @FXML private TableColumn<Clase, String> colNombre;
    @FXML private TableColumn<Clase, String> colProfesor;
    @FXML private TableColumn<Clase, String> colFecha;
    @FXML private TableColumn<Clase, String> colHorario;
    @FXML private TableColumn<Clase, Integer> colSesiones;
    @FXML private TableColumn<Clase, String> colCostoSesion;
    @FXML private TableColumn<Clase, String> colCostoTotal;
    @FXML private TableColumn<Clase, String> colCupos;

    @FXML private Label lblMensaje;

    private final TallerRepository repositorio = TallerRepository.getInstance();

    /** null = registrando una clase nueva; distinto de null = editando esa clase. */
    private Clase enEdicion;

    private Map<String, Integer> cuposPorClase = new HashMap<>();

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Animacion.TIPO, Pintura.TIPO, Dibujo.TIPO));
        cbBloque.setItems(FXCollections.observableArrayList(BloqueHorario.values()));
        cbTipoPintura.setItems(FXCollections.observableArrayList(TipoPintura.values()));
        cbSoporte.setItems(FXCollections.observableArrayList(SoportePintura.values()));
        cbModalidad.setItems(FXCollections.observableArrayList(ModalidadDibujo.values()));
        spCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                Clase.MIN_SESIONES, Clase.MAX_SESIONES, 1));
        lblDuracion.setText(Clase.DURACION_HORAS + " horas");

        // Domingos y fechas pasadas quedan deshabilitados en el calendario
        dpFecha.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty && item != null
                        && (item.getDayOfWeek() == DayOfWeek.SUNDAY || item.isBefore(LocalDate.now()))) {
                    setDisable(true);
                    setStyle("-fx-background-color: #eeeeee;");
                }
            }
        });

        cbTipo.valueProperty().addListener((obs, anterior, nuevo) -> {
            actualizarSecciones();
            actualizarCostoPreview();
        });
        cbModalidad.valueProperty().addListener((obs, anterior, nuevo) -> {
            actualizarEquipoDibujo();
            actualizarCostoPreview();
        });

        // Recalcular el costo en vivo cuando cambia cualquier dato que lo afecta
        spCantidad.getEditor().textProperty().addListener((obs, a, n) -> actualizarCostoPreview());
        spCantidad.valueProperty().addListener((obs, a, n) -> actualizarCostoPreview());
        chkLicencia.selectedProperty().addListener((obs, a, n) -> actualizarCostoPreview());
        chkPersonalizada.selectedProperty().addListener((obs, a, n) -> actualizarCostoPreview());
        chkEquipoAnimacion.selectedProperty().addListener((obs, a, n) -> actualizarCostoPreview());
        cbTipoPintura.valueProperty().addListener((obs, a, n) -> actualizarCostoPreview());
        cbSoporte.valueProperty().addListener((obs, a, n) -> actualizarCostoPreview());
        chkMaterial.selectedProperty().addListener((obs, a, n) -> actualizarCostoPreview());
        chkEquipoDibujo.selectedProperty().addListener((obs, a, n) -> actualizarCostoPreview());

        configurarTabla();
        cargarProfesores();
        cargarTabla();
        actualizarSecciones();
        actualizarCostoPreview();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdClase()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colProfesor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProfesor().getNombreCompleto()));
        colFecha.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFecha().format(FORMATO_FECHA)));
        colHorario.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBloqueHorario().getEtiqueta()));
        colSesiones.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getCantidadClases()));
        colCostoSesion.setCellValueFactory(d -> new SimpleStringProperty(formatearCosto(d.getValue().calcularCostoSesion())));
        colCostoTotal.setCellValueFactory(d -> new SimpleStringProperty(formatearCosto(d.getValue().calcularCosto())));
        colCupos.setCellValueFactory(d -> new SimpleStringProperty(
                cuposPorClase.getOrDefault(d.getValue().getIdClase(), 0) + "/" + TallerRepository.CUPO_MAXIMO));
    }

    // ------------------------------------------------------------- Acciones

    @FXML
    private void registrar() {
        try {
            Clase clase = crearDesdeFormulario();
            boolean esNueva = enEdicion == null;
            repositorio.guardarClase(clase, esNueva);
            cargarTabla();
            limpiarFormulario();
            mostrarExito(esNueva ? "Clase " + clase.getIdClase() + " registrada correctamente."
                    : "Clase " + clase.getIdClase() + " actualizada correctamente.");
        } catch (IllegalArgumentException | ReglaNegocioException ex) {
            mostrarError(ex.getMessage());
        } catch (PersistenciaException ex) {
            mostrarError(detalleError(ex));
        }
    }

    @FXML
    private void editar() {
        Clase seleccionada = tablaClases.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarInfo("Selecciona una clase de la tabla para editarla.");
            return;
        }
        enEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        txtIdClase.setText(seleccionada.getIdClase());
        txtIdClase.setDisable(true);
        txtNombre.setText(seleccionada.getNombre());
        cbProfesor.setValue(seleccionada.getProfesor());
        spCantidad.getValueFactory().setValue(seleccionada.getCantidadClases());
        spCantidad.getEditor().setText(String.valueOf(seleccionada.getCantidadClases()));
        dpFecha.setValue(seleccionada.getFecha());
        cbBloque.setValue(seleccionada.getBloqueHorario());
        chkExperiencia.setSelected(seleccionada.isTieneExperiencia());

        limpiarDatosPorTipo();
        if (seleccionada instanceof Animacion) {
            Animacion a = (Animacion) seleccionada;
            chkLicencia.setSelected(a.isTieneLicenciaPropia());
            chkPersonalizada.setSelected(a.isEsPersonalizada());
            chkEquipoAnimacion.setSelected(a.isTieneEquipo());
        } else if (seleccionada instanceof Pintura) {
            Pintura p = (Pintura) seleccionada;
            cbTipoPintura.setValue(p.getTipoPintura());
            cbSoporte.setValue(p.getSoporte());
            chkMaterial.setSelected(p.isTieneMaterial());
        } else if (seleccionada instanceof Dibujo) {
            Dibujo d = (Dibujo) seleccionada;
            cbModalidad.setValue(d.getModalidad());
            chkEquipoDibujo.setSelected(d.isTieneEquipo());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        actualizarCostoPreview();
        mostrarInfo("Editando la clase " + seleccionada.getIdClase() + ".");
    }

    @FXML
    private void cancelarEdicion() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void eliminar() {
        Clase seleccionada = tablaClases.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarInfo("Selecciona una clase de la tabla para eliminarla.");
            return;
        }
        if (!confirmar("¿Eliminar la clase " + seleccionada + "?")) {
            return;
        }
        try {
            repositorio.eliminarClase(seleccionada.getIdClase());
            if (seleccionada.equals(enEdicion)) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito("Clase " + seleccionada.getIdClase() + " eliminada.");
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

    // ------------------------------------------------------------- Formulario

    /** Construye la clase con los datos del formulario. Lanza IllegalArgumentException si algo no es válido. */
    private Clase crearDesdeFormulario() {
        int cantidad = leerEntero(spCantidad.getEditor().getText(), "La cantidad de clases");
        return construirClase(txtIdClase.getText(), txtNombre.getText(), cantidad, cbProfesor.getValue(),
                dpFecha.getValue(), cbBloque.getValue());
    }

    /** Crea la subclase que corresponde al tipo elegido, con los datos propios de ese tipo. */
    private Clase construirClase(String id, String nombre, int cantidad, Profesor profesor,
                                 LocalDate fecha, BloqueHorario bloque) {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debes seleccionar el tipo de clase.");
        }
        boolean experiencia = chkExperiencia.isSelected();
        switch (tipo) {
            case Animacion.TIPO:
                return new Animacion(id, nombre, cantidad, profesor, experiencia, fecha, bloque,
                        chkLicencia.isSelected(), chkPersonalizada.isSelected(), chkEquipoAnimacion.isSelected());
            case Pintura.TIPO:
                return new Pintura(id, nombre, cantidad, profesor, experiencia, fecha, bloque,
                        cbTipoPintura.getValue(), cbSoporte.getValue(), chkMaterial.isSelected());
            case Dibujo.TIPO:
                return new Dibujo(id, nombre, cantidad, profesor, experiencia, fecha, bloque,
                        cbModalidad.getValue(), chkEquipoDibujo.isSelected());
            default:
                throw new IllegalArgumentException("Tipo de clase desconocido: " + tipo);
        }
    }

    /** Recalcula "Costo por sesión: $X — Total: $Y" con los datos que haya en el formulario. */
    private void actualizarCostoPreview() {
        try {
            int cantidad = leerEntero(spCantidad.getEditor().getText(), "La cantidad de clases");
            LocalDate fecha = LocalDate.now();
            if (fecha.getDayOfWeek() == DayOfWeek.SUNDAY) {
                fecha = fecha.plusDays(1);
            }
            // Datos de relleno para lo que no afecta el costo
            Clase vistaPrevia = construirClase("PREV01", "Vista previa", cantidad, PROFESOR_VISTA_PREVIA,
                    fecha, BloqueHorario.B1);
            lblCostoPreview.setText("Costo por sesión: " + formatearCosto(vistaPrevia.calcularCostoSesion())
                    + " — Total: " + formatearCosto(vistaPrevia.calcularCosto()));
        } catch (IllegalArgumentException ex) {
            lblCostoPreview.setText("Costo por sesión: — (" + ex.getMessage() + ")");
        }
    }

    /** Habilita solo la sección de datos del tipo de clase seleccionado. */
    private void actualizarSecciones() {
        String tipo = cbTipo.getValue();
        gridAnimacion.setDisable(!Animacion.TIPO.equals(tipo));
        gridPintura.setDisable(!Pintura.TIPO.equals(tipo));
        gridDibujo.setDisable(!Dibujo.TIPO.equals(tipo));
        actualizarEquipoDibujo();
    }

    /** El equipo de dibujo solo aplica a la modalidad digital. */
    private void actualizarEquipoDibujo() {
        boolean digital = cbModalidad.getValue() == ModalidadDibujo.DIGITAL;
        chkEquipoDibujo.setDisable(!digital);
        if (!digital) {
            chkEquipoDibujo.setSelected(false);
        }
    }

    private void limpiarDatosPorTipo() {
        chkLicencia.setSelected(false);
        chkPersonalizada.setSelected(false);
        chkEquipoAnimacion.setSelected(false);
        cbTipoPintura.setValue(null);
        cbSoporte.setValue(null);
        chkMaterial.setSelected(false);
        cbModalidad.setValue(null);
        chkEquipoDibujo.setSelected(false);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setValue(null);
        txtIdClase.clear();
        txtIdClase.setDisable(false);
        txtNombre.clear();
        cbProfesor.setValue(null);
        spCantidad.getValueFactory().setValue(1);
        spCantidad.getEditor().setText("1");
        dpFecha.setValue(null);
        cbBloque.setValue(null);
        chkExperiencia.setSelected(false);
        limpiarDatosPorTipo();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        tablaClases.getSelectionModel().clearSelection();
        actualizarSecciones();
        actualizarCostoPreview();
    }

    private void cargarProfesores() {
        try {
            cbProfesor.setItems(FXCollections.observableArrayList(repositorio.listarProfesores()));
        } catch (PersistenciaException ex) {
            cbProfesor.getItems().clear();
            mostrarError(detalleError(ex));
        }
    }

    private void cargarTabla() {
        try {
            cuposPorClase = repositorio.contarCuposPorClase();
            tablaClases.setItems(FXCollections.observableArrayList(repositorio.listarClases()));
        } catch (PersistenciaException ex) {
            cuposPorClase = new HashMap<>();
            tablaClases.getItems().clear();
            mostrarError(detalleError(ex));
        }
    }

    // ------------------------------------------------------------- Utilidades

    private int leerEntero(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " es obligatoria.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(campo + " debe ser un número entero.");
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
