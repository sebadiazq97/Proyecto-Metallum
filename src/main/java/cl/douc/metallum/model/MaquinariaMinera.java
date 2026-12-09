package cl.douc.metallum.model;
import java.lang.reflect.Constructor;
/**
 *Clase base abstracta para toda la maquinaria minera gestionada en Metallum.
 */
public abstract class MaquinariaMinera implements Inspeccionable {

    public static final String ESTADO_OPERATIVO = "Operativo";
    public static final String ESTADO_EN_MANTENCION = "En Mantención";
    public static final String ESTADO_FUERA_DE_SERVICIO = "Fuera de Servicio";
    public static final String ESTADO_RETIRADO = "Retirado";

    private int id;
    private final String codigoInterno;
    private String marca;
    private String modelo;
    private int anioFabricacion;
    private double horasOperacion;
    private String estado;
    private EmpresaMinera empresa;

    /**
     * Constructor para registrar una maquinaria nueva (id = 0 y estado inicial Operativo).
     */
    protected MaquinariaMinera(String codigoInterno, String marca, String modelo,
                               int anioFabricacion, double horasOperacion, EmpresaMinera empresa) {
        this.id = 0;
        this.codigoInterno = validarCodigoInterno(codigoInterno);
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setHorasOperacion(horasOperacion);
        this.estado = ESTADO_OPERATIVO;
        setEmpresa(empresa);
    }
    /**
      * Constructor completo para reconstruir un registro persistido desde MySQL.
      */
    protected MaquinariaMinera(int id, String codigoInterno, String marca, String modelo,
                               int anioFabricacion, double horasOperacion, String estado,
                               EmpresaMinera empresa) {
        setId(id);
        this.codigoInterno = validarCodigoInterno(codigoInterno);
        setMarca(marca);
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setHorasOperacion(horasOperacion);
        setEstado(estado);
        setEmpresa(empresa);
    }

    private String validarCodigoInterno(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código interno es obligatorio.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.matches("MT-[A-Z]{3}-\\d{3}")) {
            throw new IllegalArgumentException("El código interno debe tener el formato MT-XXX-000 (ej: MT-CAM-001).");
        }
        return limpio;
    }

}