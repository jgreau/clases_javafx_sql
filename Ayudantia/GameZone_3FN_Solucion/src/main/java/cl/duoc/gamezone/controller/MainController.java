package cl.duoc.gamezone.controller;

import cl.duoc.gamezone.dao.VideojuegoDAO;
import cl.duoc.gamezone.dao.PersistenciaException;
import cl.duoc.gamezone.dao.VideojuegoJdbcDAO;
import cl.duoc.gamezone.model.JuegoDigital;
import cl.duoc.gamezone.model.JuegoFisico;
import cl.duoc.gamezone.model.Videojuego;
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
 * Accede a los datos únicamente a través de la interfaz VideojuegoDAO.
 */
public class MainController {

    // =====================================================================
    // EP3: asigna aquí tu implementación de VideojuegoDAO
    //      (por ejemplo: = new MiImplementacionDAO();).
    //      No es necesario modificar ninguna otra parte de esta clase.
    // =====================================================================
    private final VideojuegoDAO dao = new VideojuegoJdbcDAO();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtTamanio;
    @FXML private TextField txtPlataforma;
    @FXML private CheckBox chkParche;
    @FXML private CheckBox chkAcceso;
    @FXML private TextField txtDlc;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Videojuego> tabla;
    @FXML private TableColumn<Videojuego, Integer> colId;
    @FXML private TableColumn<Videojuego, String> colTipo;
    @FXML private TableColumn<Videojuego, String> colTitulo;
    @FXML private TableColumn<Videojuego, Integer> colAnio;
    @FXML private TableColumn<Videojuego, Double> colTamanio;
    @FXML private TableColumn<Videojuego, String> colPrecio;

    @FXML private Label lblMensaje;

    /** Videojuego que se está editando; null cuando el formulario registra uno nuevo. */
    private Videojuego enEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(JuegoDigital.TIPO, JuegoFisico.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colAnio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioLanzamiento()));
        colTamanio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getTamanioGb()));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecio())));
        tabla.setPlaceholder(new Label("No hay videojuegos para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        Videojuego videojuego;
        try {
            videojuego = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(videojuego);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(videojuego) + " registrado correctamente.");
            } else {
                videojuego.setId(enEdicion.getId());
                dao.actualizar(videojuego);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(videojuego) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Videojuego seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un videojuego de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtTitulo.setText(seleccionado.getTitulo());
        txtAnio.setText(String.valueOf(seleccionado.getAnioLanzamiento()));
        txtTamanio.setText(String.valueOf(seleccionado.getTamanioGb()));
        if (seleccionado instanceof JuegoDigital digital) {
            txtPlataforma.setText(digital.getPlataforma());
            chkParche.setSelected(digital.isParcheDiaUno());
            chkAcceso.setSelected(digital.tieneAccesoAnticipado());
        } else if (seleccionado instanceof JuegoFisico fisico) {
            txtDlc.setText(String.valueOf(fisico.getDlcIncluidos()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtTitulo.requestFocus();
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
        Videojuego seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un videojuego de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer todos los videojuegos desde el almacenamiento y los muestra en la tabla. */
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
            mostrarError("Aún no hay una implementación de VideojuegoDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private Videojuego crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de videojuego.");
        }
        String titulo = txtTitulo.getText();
        int anio = leerEntero(txtAnio.getText(), "El año de lanzamiento debe ser un número entero.");
        double tamanio = leerDecimal(txtTamanio.getText(), "El tamaño debe ser un número.");

        if (JuegoDigital.TIPO.equals(tipo)) {
            JuegoDigital digital = new JuegoDigital(titulo, anio, tamanio,
                    txtPlataforma.getText(), chkParche.isSelected());
            if (chkAcceso.isSelected()) {
                digital.activarAccesoAnticipado();
            }
            return digital;
        }
        int dlc = leerEntero(txtDlc.getText(), "La cantidad de DLC debe ser un número entero.");
        return new JuegoFisico(titulo, anio, tamanio, dlc);
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esDigital = JuegoDigital.TIPO.equals(cbTipo.getValue());
        boolean esFisico = JuegoFisico.TIPO.equals(cbTipo.getValue());
        txtPlataforma.setDisable(!esDigital);
        chkParche.setDisable(!esDigital);
        chkAcceso.setDisable(!esDigital);
        txtDlc.setDisable(!esFisico);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtTitulo.clear();
        txtAnio.clear();
        txtTamanio.clear();
        txtPlataforma.clear();
        chkParche.setSelected(false);
        chkAcceso.setSelected(false);
        txtDlc.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Videojuego videojuego) {
        return videojuego.getTitulo() + " (" + videojuego.getTipo() + ")";
    }

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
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
