package cl.duoc.metallum.controller;

import cl.duoc.metallum.dao.PersistenciaException;
import cl.duoc.metallum.model.CamionExtraccion;
import cl.duoc.metallum.model.EmpresaMinera;
import cl.duoc.metallum.model.ExcavadoraHidraulica;
import cl.duoc.metallum.model.MaquinariaMinera;
import cl.duoc.metallum.model.Perforadora;
import cl.duoc.metallum.repository.MetallumRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

/**
 * Controlador modal para registrar y editar maquinarias.
 * Calcula el costo estimado delegando en el método polimórfico del modelo.
 */
public class FormularioController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtHoras;
    @FXML private ComboBox<EmpresaMinera> cbEmpresa;
    @FXML private ComboBox<String> cbEstado;

    @FXML private TextField txtCapacidadToneladas;
    @FXML private ComboBox<String> cbTipoTraccion;
    @FXML private TextField txtCapacidadBalde;
    @FXML private ComboBox<String> cbTrenRodaje;
    @FXML private TextField txtDiametroPulgadas;
    @FXML private ComboBox<String> cbSistemaPerforacion;

    @FXML private Label lblCostoEstimado;
    @FXML private Label lblError;

    private MetallumRepository repository;
    private MaquinariaMinera maquinariaEditar;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(
                CamionExtraccion.TIPO,
                ExcavadoraHidraulica.TIPO,
                Perforadora.TIPO
        ));
        cbEstado.setItems(FXCollections.observableArrayList(
                MaquinariaMinera.ESTADO_OPERATIVO,
                MaquinariaMinera.ESTADO_EN_MANTENCION,
                MaquinariaMinera.ESTADO_FUERA_DE_SERVICIO,
                MaquinariaMinera.ESTADO_RETIRADO
        ));
        cbTipoTraccion.setItems(FXCollections.observableArrayList(
                CamionExtraccion.TRACCION_MECANICA,
                CamionExtraccion.TRACCION_DIESEL_ELECTRICA
        ));
        cbTrenRodaje.setItems(FXCollections.observableArrayList(
                ExcavadoraHidraulica.TREN_ORUGAS,
                ExcavadoraHidraulica.TREN_NEUMATICOS
        ));
        cbSistemaPerforacion.setItems(FXCollections.observableArrayList(
                Perforadora.SISTEMA_ROTATIVA,
                Perforadora.SISTEMA_ROTOPERCUSION
        ));

        cbTipo.valueProperty().addListener((obs, oldVal, newVal) -> {
            actualizarCamposPorTipo(newVal);
            actualizarCostoEstimado();
        });

        txtCapacidadToneladas.textProperty().addListener((obs, o, n) -> actualizarCostoEstimado());
        cbTipoTraccion.valueProperty().addListener((obs, o, n) -> actualizarCostoEstimado());
        txtCapacidadBalde.textProperty().addListener((obs, o, n) -> actualizarCostoEstimado());
        cbTrenRodaje.valueProperty().addListener((obs, o, n) -> actualizarCostoEstimado());
        txtDiametroPulgadas.textProperty().addListener((obs, o, n) -> actualizarCostoEstimado());
        cbSistemaPerforacion.valueProperty().addListener((obs, o, n) -> actualizarCostoEstimado());

        actualizarCamposPorTipo(null);
    }

    public void inicializarDatos(MetallumRepository repository, MaquinariaMinera maquinariaEditar) {
        this.repository = repository;
        this.maquinariaEditar = maquinariaEditar;

        cargarEmpresas();

        if (maquinariaEditar == null) {
            lblTituloFormulario.setText("Registrar Maquinaria");
            cbEstado.setValue(MaquinariaMinera.ESTADO_OPERATIVO);
            cbEstado.setDisable(true);
            txtCodigo.setDisable(false);
            cbTipo.setDisable(false);
        } else {
            lblTituloFormulario.setText("Editar Maquinaria — " + maquinariaEditar.getCodigoInterno());
            cargarMaquinariaEnFormulario(maquinariaEditar);
        }
        actualizarCostoEstimado();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cargarEmpresas() {
        if (repository == null) {
            lblError.setText("No hay repositorio disponible para cargar empresas.");
            return;
        }
        try {
            List<EmpresaMinera> empresas = repository.obtenerEmpresas();
            cbEmpresa.setItems(FXCollections.observableArrayList(empresas));
            if (empresas.isEmpty()) {
                lblError.setText("No hay empresas registradas. Cree una empresa primero desde 'Gestionar Empresas'.");
            }
        } catch (PersistenciaException e) {
            lblError.setText("Error al cargar empresas: " + e.getMessage());
        }
    }

    private void cargarMaquinariaEnFormulario(MaquinariaMinera m) {
        txtCodigo.setText(m.getCodigoInterno());
        txtCodigo.setDisable(true);
        cbTipo.setValue(m.getTipo());
        cbTipo.setDisable(true);
        txtMarca.setText(m.getMarca());
        txtModelo.setText(m.getModelo());
        txtAnio.setText(String.valueOf(m.getAnioFabricacion()));
        txtHoras.setText(String.valueOf(m.getHorasOperacion()));
        cbEmpresa.setValue(m.getEmpresa());
        cbEstado.setValue(m.getEstado());
        cbEstado.setDisable(false);

        actualizarCamposPorTipo(m.getTipo());

        if (m instanceof CamionExtraccion c) {
            txtCapacidadToneladas.setText(String.valueOf(c.getCapacidadToneladas()));
            cbTipoTraccion.setValue(c.getTipoTraccion());
        } else if (m instanceof ExcavadoraHidraulica e) {
            txtCapacidadBalde.setText(String.valueOf(e.getCapacidadBaldeM3()));
            cbTrenRodaje.setValue(e.getTrenRodaje());
        } else if (m instanceof Perforadora p) {
            txtDiametroPulgadas.setText(String.valueOf(p.getDiametroPulgadas()));
            cbSistemaPerforacion.setValue(p.getSistemaPerforacion());
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esCamion = CamionExtraccion.TIPO.equals(tipo);
        boolean esExcavadora = ExcavadoraHidraulica.TIPO.equals(tipo);
        boolean esPerforadora = Perforadora.TIPO.equals(tipo);

        txtCapacidadToneladas.setDisable(!esCamion);
        cbTipoTraccion.setDisable(!esCamion);

        txtCapacidadBalde.setDisable(!esExcavadora);
        cbTrenRodaje.setDisable(!esExcavadora);

        txtDiametroPulgadas.setDisable(!esPerforadora);
        cbSistemaPerforacion.setDisable(!esPerforadora);
    }

    /**
     * Instancia el subtipo correspondiente del modelo para obtener el costo estimado
     * usando el método polimórfico calcularCostoMantencion(), sin duplicar fórmulas aquí.
     */
    private void actualizarCostoEstimado() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            lblCostoEstimado.setText("$0");
            return;
        }

        try {
            EmpresaMinera empBase = cbEmpresa.getValue() != null
                    ? cbEmpresa.getValue()
                    : new EmpresaMinera("11.111.111-1", "Referencia", EmpresaMinera.FAENA_ESCONDIDA, "912345678");

            MaquinariaMinera preview = null;
            if (CamionExtraccion.TIPO.equals(tipo)) {
                double cap = parseDoubleFlexible(txtCapacidadToneladas.getText());
                String traccion = cbTipoTraccion.getValue();
                if (traccion != null) {
                    preview = new CamionExtraccion("MT-TMP-000", "TMP", "TMP", 2024, 0.0, empBase, cap, traccion);
                }
            } else if (ExcavadoraHidraulica.TIPO.equals(tipo)) {
                double balde = parseDoubleFlexible(txtCapacidadBalde.getText());
                String tren = cbTrenRodaje.getValue();
                if (tren != null) {
                    preview = new ExcavadoraHidraulica("MT-TMP-000", "TMP", "TMP", 2024, 0.0, empBase, balde, tren);
                }
            } else if (Perforadora.TIPO.equals(tipo)) {
                int diam = Integer.parseInt(txtDiametroPulgadas.getText().trim());
                String sistema = cbSistemaPerforacion.getValue();
                if (sistema != null) {
                    preview = new Perforadora("MT-TMP-000", "TMP", "TMP", 2024, 0.0, empBase, diam, sistema);
                }
            }

            if (preview != null) {
                lblCostoEstimado.setText(formatearMoneda(preview.calcularCostoMantencion()));
            } else {
                lblCostoEstimado.setText("$0");
            }
        } catch (IllegalArgumentException e) {
            lblCostoEstimado.setText("$0");
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");

        if (repository == null) {
            lblError.setText("No hay repositorio disponible para guardar la maquinaria.");
            return;
        }

        try {
            MaquinariaMinera maquinaria = construirMaquinariaDesdeFormulario();

            if (maquinariaEditar == null) {
                repository.registrarMaquinaria(maquinaria);
            } else {
                repository.actualizarMaquinaria(maquinaria);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (NumberFormatException e) {
            lblError.setText("Revise los campos numéricos (año, horas y atributos específicos).");
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    private MaquinariaMinera construirMaquinariaDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de maquinaria.");
        }

        String codigo = txtCodigo.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int anio = Integer.parseInt(txtAnio.getText().trim());
        double horas = parseDoubleFlexible(txtHoras.getText());
        EmpresaMinera empresa = cbEmpresa.getValue();
        if (empresa == null) {
            throw new IllegalArgumentException("Debe seleccionar una empresa minera.");
        }
        String estado = cbEstado.getValue();

        if (CamionExtraccion.TIPO.equals(tipo)) {
            double capacidad = parseDoubleFlexible(txtCapacidadToneladas.getText());
            String traccion = cbTipoTraccion.getValue();
            if (maquinariaEditar == null) {
                return new CamionExtraccion(codigo, marca, modelo, anio, horas, empresa, capacidad, traccion);
            }
            return new CamionExtraccion(maquinariaEditar.getId(), codigo, marca, modelo, anio, horas, estado, empresa, capacidad, traccion);

        } else if (ExcavadoraHidraulica.TIPO.equals(tipo)) {
            double balde = parseDoubleFlexible(txtCapacidadBalde.getText());
            String tren = cbTrenRodaje.getValue();
            if (maquinariaEditar == null) {
                return new ExcavadoraHidraulica(codigo, marca, modelo, anio, horas, empresa, balde, tren);
            }
            return new ExcavadoraHidraulica(maquinariaEditar.getId(), codigo, marca, modelo, anio, horas, estado, empresa, balde, tren);

        } else if (Perforadora.TIPO.equals(tipo)) {
            int diametro = Integer.parseInt(txtDiametroPulgadas.getText().trim());
            String sistema = cbSistemaPerforacion.getValue();
            if (maquinariaEditar == null) {
                return new Perforadora(codigo, marca, modelo, anio, horas, empresa, diametro, sistema);
            }
            return new Perforadora(maquinariaEditar.getId(), codigo, marca, modelo, anio, horas, estado, empresa, diametro, sistema);
        }

        throw new IllegalArgumentException("Tipo de maquinaria no soportado.");
    }

    private double parseDoubleFlexible(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new NumberFormatException("Campo numérico vacío");
        }
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }

    private String formatearMoneda(double valor) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.forLanguageTag("es-CL"));
        simbolos.setGroupingSeparator('.');
        DecimalFormat formato = new DecimalFormat("$#,##0", simbolos);
        return formato.format(valor);
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}