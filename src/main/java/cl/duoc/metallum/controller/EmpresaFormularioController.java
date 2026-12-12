package cl.duoc.metallum.controller;

import cl.duoc.metallum.dao.PersistenciaException;
import cl.duoc.metallum.model.EmpresaMinera;
import cl.duoc.metallum.repository.MetallumRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador modal para registrar y editar una EmpresaMinera.
 */
public class EmpresaFormularioController {

    @FXML private Label lblTituloEmpresa;
    @FXML private TextField txtRut;
    @FXML private TextField txtRazonSocial;
    @FXML private ComboBox<String> cbFaena;
    @FXML private TextField txtTelefono;
    @FXML private Label lblError;

    private MetallumRepository repository;
    private EmpresaMinera empresaEditar;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cbFaena.setItems(FXCollections.observableArrayList(
                EmpresaMinera.FAENA_ESCONDIDA,
                EmpresaMinera.FAENA_CHUQUICAMATA,
                EmpresaMinera.FAENA_COLLAHUASI,
                EmpresaMinera.FAENA_EL_TENIENTE,
                EmpresaMinera.FAENA_LOS_PELAMBRES
        ));
    }

    public void inicializarDatos(MetallumRepository repository, EmpresaMinera empresaEditar) {
        this.repository = repository;
        this.empresaEditar = empresaEditar;

        if (empresaEditar == null) {
            lblTituloEmpresa.setText("Registrar Empresa Minera");
        } else {
            lblTituloEmpresa.setText("Editar Empresa Minera");
            txtRut.setText(empresaEditar.getRut());
            txtRazonSocial.setText(empresaEditar.getRazonSocial());
            cbFaena.setValue(empresaEditar.getFaena());
            txtTelefono.setText(empresaEditar.getTelefono());
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");

        if (repository == null) {
            lblError.setText("No hay repositorio disponible para guardar la empresa.");
            return;
        }

        try {
            String rut = txtRut.getText();
            String razonSocial = txtRazonSocial.getText();
            String faena = cbFaena.getValue();
            String telefono = txtTelefono.getText();

            if (empresaEditar == null) {
                EmpresaMinera nueva = new EmpresaMinera(rut, razonSocial, faena, telefono);
                repository.registrarEmpresa(nueva);
            } else {
                EmpresaMinera actualizada = new EmpresaMinera(
                        empresaEditar.getId(), rut, razonSocial, faena, telefono
                );
                repository.actualizarEmpresa(actualizada);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtRut.getScene().getWindow();
        stage.close();
    }
}