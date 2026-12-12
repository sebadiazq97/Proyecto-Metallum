package cl.duoc.metallum.controller;

import cl.duoc.metallum.dao.PersistenciaException;
import cl.duoc.metallum.model.CamionExtraccion;
import cl.duoc.metallum.model.ExcavadoraHidraulica;
import cl.duoc.metallum.model.MaquinariaMinera;
import cl.duoc.metallum.model.Perforadora;
import cl.duoc.metallum.repository.MetallumRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controlador de la ventana principal de gestión de maquinarias.
 */
public class MainController {

    private static final String OPCION_TODOS_TIPOS = "Todos los tipos";
    private static final String OPCION_TODOS_ESTADOS = "Todos los estados";
    private static final String RUTA_LOGO_BANNER = "/cl/duoc/metallum/view/imagenes/logo-metallum.png";
    private static final String RUTA_EMPRESAS_VIEW = "/cl/duoc/metallum/view/empresas-view.fxml";
    private static final String RUTA_FORMULARIO_VIEW = "/cl/duoc/metallum/view/formulario-view.fxml";

    @FXML private ImageView imgBanner;
    @FXML private Label lblEstadoConexion;
    @FXML private Label lblTotalMaquinarias;
    @FXML private Label lblOperativas;
    @FXML private Label lblMantencion;
    @FXML private Label lblFueraServicio;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private ComboBox<String> cbFiltroEstado;

    @FXML private TableView<MaquinariaMinera> tablaMaquinarias;
    @FXML private TableColumn<MaquinariaMinera, String> colCodigo;
    @FXML private TableColumn<MaquinariaMinera, String> colTipo;
    @FXML private TableColumn<MaquinariaMinera, String> colMarca;
    @FXML private TableColumn<MaquinariaMinera, String> colModelo;
    @FXML private TableColumn<MaquinariaMinera, String> colEmpresa;
    @FXML private TableColumn<MaquinariaMinera, String> colEstado;
    @FXML private TableColumn<MaquinariaMinera, String> colHoras;
    @FXML private TableColumn<MaquinariaMinera, String> colCosto;

    @FXML private Label lblContadorRegistros;

    private MetallumRepository repository;
    private List<MaquinariaMinera> listaMaquinarias = new ArrayList<>();
    private final ObservableList<MaquinariaMinera> datosTabla = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cargarBannerOpcional();
        configurarColumnas();
        configurarFiltros();
        tablaMaquinarias.setItems(datosTabla);
    }

    public void setRepository(MetallumRepository repository) {
        this.repository = repository;
        actualizarEstadoConexion();
        cargarMaquinarias();
    }

    private void cargarBannerOpcional() {
        if (imgBanner == null || imgBanner.getImage() != null) {
            return;
        }
        URL recurso = getClass().getResource(RUTA_LOGO_BANNER);
        if (recurso != null) {
            imgBanner.setImage(new Image(recurso.toExternalForm()));
        }
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigoInterno()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colMarca.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMarca()));
        colModelo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModelo()));
        colEmpresa.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmpresa().getRazonSocial()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colHoras.setCellValueFactory(data -> new SimpleStringProperty(formatearHoras(data.getValue().getHorasOperacion())));
        colCosto.setCellValueFactory(data -> new SimpleStringProperty(formatearMoneda(data.getValue().calcularCostoMantencion())));
    }

    private void configurarFiltros() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList(
                OPCION_TODOS_TIPOS,
                CamionExtraccion.TIPO,
                ExcavadoraHidraulica.TIPO,
                Perforadora.TIPO
        ));
        cbFiltroTipo.setValue(OPCION_TODOS_TIPOS);

        cbFiltroEstado.setItems(FXCollections.observableArrayList(
                OPCION_TODOS_ESTADOS,
                MaquinariaMinera.ESTADO_OPERATIVO,
                MaquinariaMinera.ESTADO_EN_MANTENCION,
                MaquinariaMinera.ESTADO_FUERA_DE_SERVICIO,
                MaquinariaMinera.ESTADO_RETIRADO
        ));
        cbFiltroEstado.setValue(OPCION_TODOS_ESTADOS);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
        cbFiltroEstado.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void actualizarEstadoConexion() {
        boolean conectado = repository != null && repository.verificarConexion();
        lblEstadoConexion.getStyleClass().removeAll("badge-conectado", "badge-desconectado");
        if (conectado) {
            lblEstadoConexion.setText("Conectado a MySQL");
            lblEstadoConexion.getStyleClass().add("badge-conectado");
        } else {
            lblEstadoConexion.setText("Sin conexión a MySQL");
            lblEstadoConexion.getStyleClass().add("badge-desconectado");
        }
    }

    private void cargarMaquinarias() {
        if (repository == null) {
            listaMaquinarias = new ArrayList<>();
            actualizarContadores();
            aplicarFiltros();
            return;
        }
        try {
            listaMaquinarias = repository.obtenerMaquinarias();
            actualizarContadores();
            aplicarFiltros();
        } catch (PersistenciaException e) {
            listaMaquinarias = new ArrayList<>();
            actualizarContadores();
            aplicarFiltros();
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar las maquinarias desde MySQL.\n" + e.getMessage());
        }
    }

    private void actualizarContadores() {
        int total = listaMaquinarias.size();
        int operativas = 0;
        int mantencion = 0;
        int fueraServicio = 0;

        for (MaquinariaMinera m : listaMaquinarias) {
            if (MaquinariaMinera.ESTADO_OPERATIVO.equals(m.getEstado())) {
                operativas++;
            } else if (MaquinariaMinera.ESTADO_EN_MANTENCION.equals(m.getEstado())) {
                mantencion++;
            } else if (MaquinariaMinera.ESTADO_FUERA_DE_SERVICIO.equals(m.getEstado())) {
                fueraServicio++;
            }
        }

        lblTotalMaquinarias.setText(String.valueOf(total));
        lblOperativas.setText(String.valueOf(operativas));
        lblMantencion.setText(String.valueOf(mantencion));
        lblFueraServicio.setText(String.valueOf(fueraServicio));
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cbFiltroTipo.getValue();
        String estadoSeleccionado = cbFiltroEstado.getValue();

        List<MaquinariaMinera> filtradas = new ArrayList<>();

        for (MaquinariaMinera m : listaMaquinarias) {
            boolean coincideTexto = texto.isEmpty()
                    || m.getCodigoInterno().toLowerCase().contains(texto)
                    || m.getMarca().toLowerCase().contains(texto)
                    || m.getModelo().toLowerCase().contains(texto)
                    || m.getEmpresa().getRazonSocial().toLowerCase().contains(texto);

            boolean coincideTipo = tipoSeleccionado == null
                    || OPCION_TODOS_TIPOS.equals(tipoSeleccionado)
                    || m.getTipo().equals(tipoSeleccionado);

            boolean coincideEstado = estadoSeleccionado == null
                    || OPCION_TODOS_ESTADOS.equals(estadoSeleccionado)
                    || m.getEstado().equals(estadoSeleccionado);

            if (coincideTexto && coincideTipo && coincideEstado) {
                filtradas.add(m);
            }
        }

        datosTabla.setAll(filtradas);
        lblContadorRegistros.setText("Mostrando " + filtradas.size() + " de " + listaMaquinarias.size() + " registros");
    }

    @FXML
    private void onLimpiarFiltros() {
        txtBuscar.clear();
        cbFiltroTipo.setValue(OPCION_TODOS_TIPOS);
        cbFiltroEstado.setValue(OPCION_TODOS_ESTADOS);
        aplicarFiltros();
    }

    @FXML
    private void onRegistrarMaquinaria() {
        abrirFormularioMaquinaria(null);
    }

    @FXML
    private void onEditarMaquinaria() {
        MaquinariaMinera seleccionada = tablaMaquinarias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Seleccione una maquinaria de la tabla para editar.");
            return;
        }
        editarMaquinaria(seleccionada);
    }

    @FXML
    private void onConsultarFicha() {
        MaquinariaMinera m = tablaMaquinarias.getSelectionModel().getSelectedItem();
        if (m == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Seleccione una maquinaria de la tabla para consultar su ficha.");
            return;
        }
        abrirFicha(m);
    }

    @FXML
    private void onEliminarMaquinaria() {
        MaquinariaMinera seleccionada = tablaMaquinarias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Seleccione una maquinaria de la tabla para eliminar.");
            return;
        }
        eliminarMaquinaria(seleccionada);
    }

    private void editarMaquinaria(MaquinariaMinera maquinaria) {
        abrirFormularioMaquinaria(maquinaria);
    }

    private void abrirFicha(MaquinariaMinera m) {
        StringBuilder detalle = new StringBuilder();
        detalle.append("Código Interno: ").append(m.getCodigoInterno()).append("\n");
        detalle.append("Tipo: ").append(m.getTipo()).append("\n");
        detalle.append("Marca / Modelo: ").append(m.getMarca()).append(" ").append(m.getModelo())
                .append(" (").append(m.getAnioFabricacion()).append(")\n");
        detalle.append("Empresa: ").append(m.getEmpresa().getRazonSocial())
                .append(" — Faena ").append(m.getEmpresa().getFaena()).append("\n");
        detalle.append("Estado: ").append(m.getEstado()).append("\n");
        detalle.append("Horas Operación: ").append(formatearHoras(m.getHorasOperacion())).append("\n");

        if (m instanceof CamionExtraccion c) {
            detalle.append("Capacidad Tolva: ").append(c.getCapacidadToneladas()).append(" ton\n");
            detalle.append("Tipo Tracción: ").append(c.getTipoTraccion()).append("\n");
        } else if (m instanceof ExcavadoraHidraulica e) {
            detalle.append("Capacidad Balde: ").append(e.getCapacidadBaldeM3()).append(" m³\n");
            detalle.append("Tren de Rodaje: ").append(e.getTrenRodaje()).append("\n");
        } else if (m instanceof Perforadora p) {
            detalle.append("Diámetro Perforación: ").append(p.getDiametroPulgadas()).append(" pulgadas\n");
            detalle.append("Sistema Perforación: ").append(p.getSistemaPerforacion()).append("\n");
        }

        detalle.append("\n--- Inspección y Costos ---\n");
        detalle.append("Horas restantes próxima mantención: ").append(m.calcularHorasRestantesMantencion()).append(" h\n");
        detalle.append("¿Requiere mantención urgente?: ").append(m.requiereMantencionUrgente() ? "SÍ" : "NO").append("\n");
        detalle.append("Costo base mantención: ").append(formatearMoneda(m.calcularCostoMantencion())).append("\n");
        detalle.append("Costo con 10% descuento convenio: ").append(formatearMoneda(m.calcularCostoMantencion(10.0)));

        mostrarAlerta(Alert.AlertType.INFORMATION, "Ficha Técnica — " + m.getCodigoInterno(), detalle.toString());
    }

    private void eliminarMaquinaria(MaquinariaMinera seleccionada) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar maquinaria " + seleccionada.getCodigoInterno() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro permanentemente de MySQL.");

        ButtonType respuesta = confirmacion.showAndWait().orElse(ButtonType.CANCEL);
        if (respuesta == ButtonType.OK) {
            try {
                repository.eliminarMaquinaria(seleccionada.getCodigoInterno());
                cargarMaquinarias();
            } catch (IllegalArgumentException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void onGestionarEmpresas() {
        try {
            URL recurso = getClass().getResource(RUTA_EMPRESAS_VIEW);
            if (recurso == null) {
                mostrarAlerta(Alert.AlertType.ERROR, "Recurso no encontrado",
                        "No se encontró la vista " + RUTA_EMPRESAS_VIEW);
                return;
            }
            FXMLLoader loader = new FXMLLoader(recurso);
            Parent root = loader.load();

            EmpresaController controller = loader.getController();
            controller.setRepository(repository);

            Stage stage = new Stage();
            stage.setTitle("Metallum — Gestión de Empresas");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.setMinWidth(700);
            stage.setMinHeight(460);
            stage.showAndWait();

            actualizarEstadoConexion();
            cargarMaquinarias();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz",
                    "No se pudo abrir la ventana de Gestión de Empresas.\n" + e.getMessage());
        }
    }

    private void abrirFormularioMaquinaria(MaquinariaMinera maquinariaEditar) {
        try {
            URL recurso = getClass().getResource(RUTA_FORMULARIO_VIEW);
            if (recurso == null) {
                mostrarAlerta(Alert.AlertType.ERROR, "Recurso no encontrado",
                        "No se encontró la vista " + RUTA_FORMULARIO_VIEW);
                return;
            }
            FXMLLoader loader = new FXMLLoader(recurso);
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializarDatos(repository, maquinariaEditar);

            Stage stage = new Stage();
            stage.setTitle(maquinariaEditar == null ? "Registrar Maquinaria" : "Editar Maquinaria");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                actualizarEstadoConexion();
                cargarMaquinarias();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz",
                    "No se pudo abrir el formulario de maquinaria.\n" + e.getMessage());
        }
    }

    private String formatearMoneda(double valor) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.forLanguageTag("es-CL"));
        simbolos.setGroupingSeparator('.');
        DecimalFormat formato = new DecimalFormat("$#,##0", simbolos);
        return formato.format(valor);
    }

    private String formatearHoras(double horas) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.forLanguageTag("es-CL"));
        simbolos.setGroupingSeparator('.');
        DecimalFormat formato = new DecimalFormat("#,##0.#", simbolos);
        return formato.format(horas) + " h";
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}