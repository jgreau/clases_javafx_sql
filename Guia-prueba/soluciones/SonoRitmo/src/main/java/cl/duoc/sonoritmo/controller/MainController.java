package cl.duoc.sonoritmo.controller;

import cl.duoc.sonoritmo.dao.ClaseMusicalDAO;
import cl.duoc.sonoritmo.dao.ClaseMusicalJdbcDAO;
import cl.duoc.sonoritmo.dao.PersistenciaException;
import cl.duoc.sonoritmo.model.ClaseGrupal;
import cl.duoc.sonoritmo.model.ClaseIndividual;
import cl.duoc.sonoritmo.model.ClaseMusical;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

/**
 * Controlador de la ventana principal: formulario, tabla y área de mensajes.
 * Accede a los datos únicamente a través de la interfaz ClaseMusicalDAO.
 */
public class MainController {

    // =====================================================================
    // EP3: asigna aquí tu implementación de ClaseMusicalDAO
    //      (por ejemplo: = new MiImplementacionDAO();).
    //      No es necesario modificar ninguna otra parte de esta clase.
    // =====================================================================
    private final ClaseMusicalDAO dao = new ClaseMusicalJdbcDAO();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDuracion;
    @FXML private TextField txtCupo;
    @FXML private TextField txtInstrumento;
    @FXML private CheckBox chkEvaluacion;
    @FXML private CheckBox chkSala;
    @FXML private TextField txtIntegrantes;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<ClaseMusical> tabla;
    @FXML private TableColumn<ClaseMusical, Integer> colId;
    @FXML private TableColumn<ClaseMusical, String> colTipo;
    @FXML private TableColumn<ClaseMusical, String> colCodigo;
    @FXML private TableColumn<ClaseMusical, Integer> colDuracion;
    @FXML private TableColumn<ClaseMusical, Integer> colCupo;
    @FXML private TableColumn<ClaseMusical, String> colCosto;

    @FXML private Label lblMensaje;

    /** Clase que se está editando; null cuando el formulario registra una nueva. */
    private ClaseMusical claseEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(ClaseIndividual.TIPO, ClaseGrupal.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoClase()));
        colDuracion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDuracionMeses()));
        colCupo.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCupoMaximo()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCosto())));
        tabla.setPlaceholder(new Label("No hay clases para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        ClaseMusical clase;
        try {
            clase = crearClaseDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (claseEnEdicion == null) {
                dao.insertar(clase);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(clase) + " registrada correctamente.");
            } else {
                clase.setId(claseEnEdicion.getId());
                dao.actualizar(clase);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(clase) + " actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        ClaseMusical seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una clase de la tabla para editar.");
            return;
        }
        claseEnEdicion = seleccionada;
        cbTipo.setValue(seleccionada.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionada.getCodigoClase());
        txtDuracion.setText(String.valueOf(seleccionada.getDuracionMeses()));
        txtCupo.setText(String.valueOf(seleccionada.getCupoMaximo()));
        if (seleccionada instanceof ClaseIndividual individual) {
            txtInstrumento.setText(individual.getInstrumento());
            chkEvaluacion.setSelected(individual.isEvaluacionNivel());
            chkSala.setSelected(individual.tieneSalaPrivada());
        } else if (seleccionada instanceof ClaseGrupal grupal) {
            txtIntegrantes.setText(String.valueOf(grupal.getIntegrantes()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtCodigo.requestFocus();
        mostrarInfo("Editando " + describir(seleccionada)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        ClaseMusical seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una clase de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionada.getId());
            if (claseEnEdicion != null && claseEnEdicion.getId() == seleccionada.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionada) + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todas las clases desde el almacenamiento y las muestra en la tabla. */
    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de ClaseMusicalDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private ClaseMusical crearClaseDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de clase.");
        }
        String codigo = txtCodigo.getText();
        int duracion = leerEntero(txtDuracion.getText(), "La duración debe ser un número entero.");
        int cupo = leerEntero(txtCupo.getText(), "El cupo máximo debe ser un número entero.");

        if (ClaseIndividual.TIPO.equals(tipo)) {
            ClaseIndividual individual = new ClaseIndividual(codigo, duracion, cupo,
                    txtInstrumento.getText(), chkEvaluacion.isSelected());
            if (chkSala.isSelected()) {
                individual.asignarSalaPrivada();
            }
            return individual;
        }
        int integrantes = leerEntero(txtIntegrantes.getText(),
                "La cantidad de integrantes debe ser un número entero.");
        return new ClaseGrupal(codigo, duracion, cupo, integrantes);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esIndividual = ClaseIndividual.TIPO.equals(cbTipo.getValue());
        boolean esGrupal = ClaseGrupal.TIPO.equals(cbTipo.getValue());
        txtInstrumento.setDisable(!esIndividual);
        chkEvaluacion.setDisable(!esIndividual);
        chkSala.setDisable(!esIndividual);
        txtIntegrantes.setDisable(!esGrupal);
    }

    private void limpiarFormulario() {
        claseEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        txtDuracion.clear();
        txtCupo.clear();
        txtInstrumento.clear();
        chkEvaluacion.setSelected(false);
        chkSala.setSelected(false);
        txtIntegrantes.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(ClaseMusical clase) {
        return clase.getCodigoClase() + " (" + clase.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
