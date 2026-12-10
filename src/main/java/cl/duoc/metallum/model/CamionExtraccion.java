package cl.duoc.metallum.model;

/**
 * Camión de extracción minera. Intervalo de inspección: 1.000 horas.
 */
public class CamionExtraccion extends MaquinariaMinera {

    public static final String TIPO = "Camión de Extracción";
    public static final String TRACCION_MECANICA = "Mecánica";
    public static final String TRACCION_DIESEL_ELECTRICA = "Diésel-Eléctrica";
    public static final int INTERVALO_INSPECCION_HORAS = 1000;

    private double capacidadToneladas;
    private String tipoTraccion;

    public CamionExtraccion(
            String codigoInterno,
            String marca,
            String modelo,
            int anioFabricacion,
            double horasOperacion,
            EmpresaMinera empresa,
            double capacidadToneladas,
            String tipoTraccion
    ) {
        super(codigoInterno, marca, modelo, anioFabricacion, horasOperacion, empresa);
        setCapacidadToneladas(capacidadToneladas);
        setTipoTraccion(tipoTraccion);
    }

    public CamionExtraccion(
            int id,
            String codigoInterno,
            String marca,
            String modelo,
            int anioFabricacion,
            double horasOperacion,
            String estado,
            EmpresaMinera empresa,
            double capacidadToneladas,
            String tipoTraccion
    ) {
        super(id, codigoInterno, marca, modelo, anioFabricacion, horasOperacion, estado, empresa);
        setCapacidadToneladas(capacidadToneladas);
        setTipoTraccion(tipoTraccion);
    }

    public double getCapacidadToneladas() {
        return capacidadToneladas;
    }

    public void setCapacidadToneladas(double capacidadToneladas) {
        if (capacidadToneladas < 50.0 || capacidadToneladas > 400.0) {
            throw new IllegalArgumentException("La capacidad de tolva debe estar entre 50.0 y 400.0 toneladas.");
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
        String limpia = tipoTraccion.trim();
        if (!limpia.equals(TRACCION_MECANICA) && !limpia.equals(TRACCION_DIESEL_ELECTRICA)) {
            throw new IllegalArgumentException("El tipo de tracción debe ser Mecánica o Diésel-Eléctrica.");
        }
        this.tipoTraccion = limpia;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = 450000.0 + (2500.0 * capacidadToneladas);
        if (TRACCION_DIESEL_ELECTRICA.equals(tipoTraccion)) {
            costo += 120000.0;
        }
        return costo;
    }

    @Override
    public int calcularHorasRestantesMantencion() {
        double residuo = getHorasOperacion() % INTERVALO_INSPECCION_HORAS;
        if (residuo == 0.0 && getHorasOperacion() > 0.0) {
            return 0;
        }
        return (int) Math.ceil(INTERVALO_INSPECCION_HORAS - residuo);
    }

    @Override
    public boolean requiereMantencionUrgente() {
        return calcularHorasRestantesMantencion() <= 50;
    }
}