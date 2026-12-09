package duoc.metallum.model;

import duoc.metallum.model.MaquinariaMinera;
import duoc.metallum.model.EmpresaMinera;

public class CamionExtraccion extends MaquinariaMinera {

    public static final String TIPO = "Camión de Extracción";
    public static final String TRACCION_MECANICA = "Mecánica";
    public static final String TRACCION_DIESEL_ELECTRICA = "Diésel-Eléctrica";

    private static final double COSTO_BASE = 450000;
    private static final double VALOR_POR_TONELADA = 2500;
    private static final double RECARGO_DIESEL_ELECTRICA = 120000;
    private static final int INTERVALO_INSPECCION_HORAS = 1000;
    private static final int UMBRAL_URGENCIA_HORAS = 50;

    private double capacidadToneladas;
    private String tipoTraccion;

    public CamionExtraccion(String codigoInterno, String marca, String modelo,
                            int anioFabricacion, double horasOperacion, EmpresaMinera empresa,
                            double capacidadToneladas, String tipoTraccion) {
        super(codigoInterno, marca, modelo, anioFabricacion, horasOperacion, empresa);
        setCapacidadToneladas(capacidadToneladas);
        setTipoTraccion(tipoTraccion);
    }

    public CamionExtraccion(int id, String codigoInterno, String marca, String modelo,
                            int anioFabricacion, double horasOperacion, String estado,
                            EmpresaMinera empresa, double capacidadToneladas, String tipoTraccion) {
        super(id, codigoInterno, marca, modelo, anioFabricacion, horasOperacion, estado, empresa);
        setCapacidadToneladas(capacidadToneladas);
        setTipoTraccion(tipoTraccion);
    }

    public double getCapacidadToneladas() {
        return capacidadToneladas;
    }

    public void setCapacidadToneladas(double capacidadToneladas) {
        if (capacidadToneladas < 50 || capacidadToneladas > 400) {
            throw new IllegalArgumentException("La capacidad de toneladas debe estar entre 50 y 400.");
        }
        this.capacidadToneladas = capacidadToneladas;
    }

    public String getTipoTraccion() {
        return tipoTraccion;
    }

    public void setTipoTraccion(String tipoTraccion) {
        if (tipoTraccion == null || tipoTraccion.isBlank()) {
            throw new IllegalArgumentException("El tipo de tracción es obligatorio.");
        }
        String limpio = tipoTraccion.trim();
        if (!limpio.equals(TRACCION_MECANICA) && !limpio.equals(TRACCION_DIESEL_ELECTRICA)) {
            throw new IllegalArgumentException("Tipo de tracción no válido. Debe ser Mecánica o Diésel-Eléctrica.");
        }
        this.tipoTraccion = limpio;
    }
    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = COSTO_BASE + (VALOR_POR_TONELADA * capacidadToneladas);
        if (TRACCION_DIESEL_ELECTRICA.equals(tipoTraccion)) {
            costo += RECARGO_DIESEL_ELECTRICA;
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

