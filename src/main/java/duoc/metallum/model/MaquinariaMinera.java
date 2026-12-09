package duoc.metallum.model;
import duoc.metallum.model.EmpresaMinera;
import duoc.metallum.model.Inspeccionable;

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

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador de la maquinaria no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigoInterno() {
        return codigoInterno;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca de la maquinaria es obligatoria.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo de la maquinaria es obligatorio.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        if (anioFabricacion < 1990 || anioFabricacion > 2026) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre 1990 y 2026.");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public double getHorasOperacion() {
        return horasOperacion;
    }

    public void setHorasOperacion(double horasOperacion) {
        if (horasOperacion < 0 || horasOperacion > 150000) {
            throw new IllegalArgumentException("Las horas de operación deben estar entre 0 y 150.000.");
        }
        this.horasOperacion = horasOperacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("El estado de la maquinaria es obligatorio.");
        }
        String limpio = estado.trim();
        if (!limpio.equals(ESTADO_OPERATIVO)
                && !limpio.equals(ESTADO_EN_MANTENCION)
                && !limpio.equals(ESTADO_FUERA_DE_SERVICIO)
                && !limpio.equals(ESTADO_RETIRADO)) {
            throw new IllegalArgumentException(
                    "Estado no válido. Debe ser Operativo, En Mantención, Fuera de Servicio o Retirado."
            );
        }
        this.estado = limpio;
    }public EmpresaMinera getEmpresa() {
        return empresa;
    }

    public void setEmpresa(EmpresaMinera empresa) {
        if (empresa == null) {
            throw new IllegalArgumentException("Debe asociar una empresa minera válida.");
        }
        this.empresa = empresa;
    }

    public abstract String getTipo();

    public abstract double calcularCostoMantencion();

    /**
     * Sobrecarga funcional que aplica un porcentaje de descuento (0% a 50%) al costo base calculado.
     */
    public double calcularCostoMantencion(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 50) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 50.");
        }
        double costoBase = calcularCostoMantencion();
        return costoBase - (costoBase * (porcentajeDescuento / 100.0));
    }

    @Override
    public String toString() {
        return codigoInterno + " - " + getTipo() + " (" + marca + " " + modelo + ")";
    }

    public abstract int calcularHorasRestantesMantencion();

    public abstract boolean requiereMantencionUrgente();
}




