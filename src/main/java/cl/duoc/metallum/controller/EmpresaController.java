package cl.duoc.metallum.controller;

import cl.duoc.metallum.dao.PersistenciaException;
import cl.duoc.metallum.model.EmpresaMinera;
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
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de la ventana secundaria de gestión de empresas mineras.
 */
public class EmpresaController {

    private static final String RUTA_FORMULARIO_EMPRESA = "/cl/duoc/metallum/view/empresa-formulario-view.fxml";

    @FXML private TextField txtBuscarEmpresa;
    @FXML private TableView<EmpresaMinera> tablaEmpresas;
    @FXML private TableColumn<EmpresaMinera, String> colRut;
    @FXML private TableColumn<EmpresaMinera, String> colRazonSocial;
    @FXML private TableColumn<EmpresaMinera, String> colFaena;
    @FXML private TableColumn<EmpresaMinera, String> colTelefono;
    @FXML private Label lblContadorEmpresas;

    private MetallumRepository repository;
    private List<EmpresaMinera> listaEmpresas = new ArrayList<>();
    private final ObservableList<EmpresaMinera> datosTabla = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRut()));
        colRazonSocial.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRazonSocial()));
        colFaena.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFaena()));
        colTelefono.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTelefono()));

        tablaEmpresas.setItems(datosTabla);
        txtBuscarEmpresa.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());
    }

    public void setRepository(MetallumRepository repository) {
        this.repository = repository;
        cargarEmpresas();
    }

    private void cargarEmpresas() {
        if (repository == null) {
            listaEmpresas = new ArrayList<>();
            aplicarFiltro();
            return;
        }
        try {
            listaEmpresas = repository.obtenerEmpresas();
            aplicarFiltro();
        } catch (PersistenciaException e) {
            listaEmpresas = new ArrayList<>();
            aplicarFiltro();
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscarEmpresa.getText() == null ? "" : txtBuscarEmpresa.getText().trim().toLowerCase();
        List<EmpresaMinera> filtradas = new ArrayList<>();

        for (EmpresaMinera emp : listaEmpresas) {
            boolean coincide = texto.isEmpty()
                    || emp.getRut().toLowerCase().contains(texto)
                    || emp.getRazonSocial().toLowerCase().contains(texto)
                    || emp.getFaena().toLowerCase().contains(texto);
            if (coincide) {
                filtradas.add(emp);
            }
        }

        datosTabla.setAll(filtradas);
        lblContadorEmpresas.setText("Mostrando " + filtradas.size() + " de " + listaEmpresas.size() + " empresas");
    }

    @FXML
    private void onRegistrarEmpresa() {
        abrirFormularioEmpresa(null);
    }

    @FXML
    private void onEditarEmpresa() {
        EmpresaMinera seleccionada = tablaEmpresas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Seleccione una empresa de la tabla para editar.");
            return;
        }
        abrirFormularioEmpresa(seleccionada);
    }

    @FXML
    private void onEliminarEmpresa() {
        EmpresaMinera seleccionada = tablaEmpresas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Seleccione una empresa de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar empresa " + seleccionada.getRazonSocial() + "?");
        confirmacion.setContentText("Solo se podrá eliminar si no tiene maquinarias asociadas.");

        ButtonType respuesta = confirmacion.showAndWait().orElse(ButtonType.CANCEL);
        if (respuesta == ButtonType.OK) {
            try {
                repository.eliminarEmpresa(seleccionada.getId());
                cargarEmpresas();
            } catch (IllegalArgumentException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormularioEmpresa(EmpresaMinera empresaEditar) {
        try {
            URL recurso = getClass().getResource(RUTA_FORMULARIO_EMPRESA);
            if (recurso == null) {
                mostrarAlerta(Alert.AlertType.ERROR, "Recurso no encontrado",
                        "No se encontró la vista " + RUTA_FORMULARIO_EMPRESA);
                return;
            }
            FXMLLoader loader = new FXMLLoader(recurso);
            Parent root = loader.load();

            EmpresaFormularioController controller = loader.getController();
            controller.inicializarDatos(repository, empresaEditar);

            Stage stage = new Stage();
            stage.setTitle(empresaEditar == null ? "Registrar Empresa" : "Editar Empresa");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarEmpresas();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz",
                    "No se pudo abrir el formulario de empresa.\n" + e.getMessage());
        }
    }

    @FXML
    private void onCerrar() {
        Stage stage = (Stage) tablaEmpresas.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}