package cl.duoc.fitzona.controller;

import cl.duoc.fitzona.dao.PlanGimnasioDAO;
import cl.duoc.fitzona.dao.PlanGimnasioJdbcDAO;
import cl.duoc.fitzona.dao.PersistenciaException;
import cl.duoc.fitzona.model.PlanGrupal;
import cl.duoc.fitzona.model.PlanPersonal;
import cl.duoc.fitzona.model.PlanGimnasio;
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
 * Accede a los datos únicamente a través de la interfaz PlanGimnasioDAO.
 */
public class MainController {

    // =====================================================================
    // EP3: asigna aquí tu implementación de PlanGimnasioDAO
    //      (por ejemplo: = new MiImplementacionDAO();).
    //      No es necesario modificar ninguna otra parte de esta clase.
    // =====================================================================
    private final PlanGimnasioDAO dao = new PlanGimnasioJdbcDAO();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDuracion;
    @FXML private TextField txtSesiones;
    @FXML private TextField txtEntrenador;
    @FXML private CheckBox chkEvaluacion;
    @FXML private CheckBox chkCasillero;
    @FXML private TextField txtClases;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<PlanGimnasio> tabla;
    @FXML private TableColumn<PlanGimnasio, Integer> colId;
    @FXML private TableColumn<PlanGimnasio, String> colTipo;
    @FXML private TableColumn<PlanGimnasio, String> colCodigo;
    @FXML private TableColumn<PlanGimnasio, Integer> colDuracion;
    @FXML private TableColumn<PlanGimnasio, Integer> colSesiones;
    @FXML private TableColumn<PlanGimnasio, String> colCosto;

    @FXML private Label lblMensaje;

    /** Plan que se está editando; null cuando el formulario registra uno nuevo. */
    private PlanGimnasio planEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(PlanPersonal.TIPO, PlanGrupal.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoPlan()));
        colDuracion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDuracionMeses()));
        colSesiones.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getSesionesMensuales()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCosto())));
        tabla.setPlaceholder(new Label("No hay planes para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        PlanGimnasio plan;
        try {
            plan = crearPlanDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (planEnEdicion == null) {
                dao.insertar(plan);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(plan) + " registrado correctamente.");
            } else {
                plan.setId(planEnEdicion.getId());
                dao.actualizar(plan);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(plan) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        PlanGimnasio seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un plan de la tabla para editar.");
            return;
        }
        planEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(seleccionado.getCodigoPlan());
        txtDuracion.setText(String.valueOf(seleccionado.getDuracionMeses()));
        txtSesiones.setText(String.valueOf(seleccionado.getSesionesMensuales()));
        if (seleccionado instanceof PlanPersonal personal) {
            txtEntrenador.setText(personal.getEntrenador());
            chkEvaluacion.setSelected(personal.isEvaluacionFisica());
            chkCasillero.setSelected(personal.tieneCasillero());
        } else if (seleccionado instanceof PlanGrupal grupal) {
            txtClases.setText(String.valueOf(grupal.getClasesSemanales()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtCodigo.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado)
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
        PlanGimnasio seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un plan de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (planEnEdicion != null && planEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todos los planes desde el almacenamiento y los muestra en la tabla. */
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
            mostrarError("Aún no hay una implementación de PlanGimnasioDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private PlanGimnasio crearPlanDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de plan.");
        }
        String codigo = txtCodigo.getText();
        int duracion = leerEntero(txtDuracion.getText(), "La duración debe ser un número entero.");
        int sesiones = leerEntero(txtSesiones.getText(), "Las sesiones al mes deben ser un número entero.");

        if (PlanPersonal.TIPO.equals(tipo)) {
            PlanPersonal personal = new PlanPersonal(codigo, duracion, sesiones,
                    txtEntrenador.getText(), chkEvaluacion.isSelected());
            if (chkCasillero.isSelected()) {
                personal.asignarCasillero();
            }
            return personal;
        }
        int clasesSemanales = leerEntero(txtClases.getText(),
                "Las clases por semana deben ser un número entero.");
        return new PlanGrupal(codigo, duracion, sesiones, clasesSemanales);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esPersonal = PlanPersonal.TIPO.equals(cbTipo.getValue());
        boolean esGrupal = PlanGrupal.TIPO.equals(cbTipo.getValue());
        txtEntrenador.setDisable(!esPersonal);
        chkEvaluacion.setDisable(!esPersonal);
        chkCasillero.setDisable(!esPersonal);
        txtClases.setDisable(!esGrupal);
    }

    private void limpiarFormulario() {
        planEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.clear();
        txtDuracion.clear();
        txtSesiones.clear();
        txtEntrenador.clear();
        chkEvaluacion.setSelected(false);
        chkCasillero.setSelected(false);
        txtClases.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(PlanGimnasio plan) {
        return plan.getCodigoPlan() + " (" + plan.getTipo() + ")";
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
