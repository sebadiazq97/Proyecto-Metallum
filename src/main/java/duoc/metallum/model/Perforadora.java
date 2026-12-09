package duoc.metallum.model;

import duoc.metallum.model.MaquinariaMinera;

/**
 * Subtipo de maquinaria: Perforadora minera.
 */
public class Perforadora extends MaquinariaMinera {

    public static final String TIPO = "Perforadora";
    public static final String SISTEMA_ROTATIVA = "Rotativa";
    public static final String SISTEMA_ROTOPERCUSION = "Rotopercusión";

    private static final double COSTO_BASE = 280000;
    private static final double VALOR_POR_PULGADA = 25000;
    private static final double RECARGO_ROTOPERCUSION = 95000;
    private static final int INTERVALO_INSPECCION_HORAS = 250;
    private static final int UMBRAL_URGENCIA_HORAS = 50;

    private int diametroPulgadas;
    private String sistemaPerforacion;

    public Perforadora(String codigoInterno, String marca, String modelo,
                       int anioFabricacion, double horasOperacion, EmpresaMinera empresa,
                       int diametroPulgadas, String sistemaPerforacion) {
        super(codigoInterno, marca, modelo, anioFabricacion, horasOperacion, empresa);
        setDiametroPulgadas(diametroPulgadas);
        setSistemaPerforacion(sistemaPerforacion);
    }

    public Perforadora(int id, String codigoInterno, String marca, String modelo,
                       int anioFabricacion, double horasOperacion, String estado,
                       EmpresaMinera empresa, int diametroPulgadas, String sistemaPerforacion) {
        super(id, codigoInterno, marca, modelo, anioFabricacion, horasOperacion, estado, empresa);
        setDiametroPulgadas(diametroPulgadas);
        setSistemaPerforacion(sistemaPerforacion);
    }

    public int getDiametroPulgadas() {
        return diametroPulgadas;
    }

    public void setDiametroPulgadas(int diametroPulgadas) {
        if (diametroPulgadas < 4 || diametroPulgadas > 16) {
            throw new IllegalArgumentException("El diámetro debe estar entre 4 y 16 pulgadas.");
        }
        this.diametroPulgadas = diametroPulgadas;
    }

    public String getSistemaPerforacion() {
        return sistemaPerforacion;
    }

    public void setSistemaPerforacion(String sistemaPerforacion) {
        if (sistemaPerforacion == null || sistemaPerforacion.isBlank()) {
            throw new IllegalArgumentException("El sistema de perforación es obligatorio.");
        }
        String limpio = sistemaPerforacion.trim();
        if (!limpio.equals(SISTEMA_ROTATIVA) && !limpio.equals(SISTEMA_ROTOPERCUSION)) {
            throw new IllegalArgumentException("Sistema no válido. Debe ser Rotativa o Rotopercusión.");
        }
        this.sistemaPerforacion = limpio;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = COSTO_BASE + (VALOR_POR_PULGADA * diametroPulgadas);
        if (SISTEMA_ROTOPERCUSION.equals(sistemaPerforacion)) {
            costo += RECARGO_ROTOPERCUSION;
        }
        return costo;
    }

    @Override
    public int calcularHorasRestantesMantencion() {
        if (getHorasOperacion() == 0) {
            return INTERVALO_INSPECCION_HORAS;
        }
        int cicloActual = (int) (getHorasOperacion() % INTERVALO_INSPECCION_HORAS);
        return cicloActual == 0 ? 0 : INTERVALO_INSPECCION_HORAS - cicloActual;
    }

    @Override
    public boolean requiereMantencionUrgente() {
        return calcularHorasRestantesMantencion() <= UMBRAL_URGENCIA_HORAS;
    }
}