package cl.duoc.metallum.model;

/**
 * Excavadora hidráulica minera. Intervalo de inspección: 500 horas.
 */
public class ExcavadoraHidraulica extends MaquinariaMinera {

    public static final String TIPO = "Excavadora Hidráulica";
    public static final String TREN_ORUGAS = "Orugas";
    public static final String TREN_NEUMATICOS = "Neumáticos";
    public static final int INTERVALO_INSPECCION_HORAS = 500;

    private double capacidadBaldeM3;
    private String trenRodaje;

    public ExcavadoraHidraulica(
            String codigoInterno,
            String marca,
            String modelo,
            int anioFabricacion,
            double horasOperacion,
            EmpresaMinera empresa,
            double capacidadBaldeM3,
            String trenRodaje
    ) {
        super(codigoInterno, marca, modelo, anioFabricacion, horasOperacion, empresa);
        setCapacidadBaldeM3(capacidadBaldeM3);
        setTrenRodaje(trenRodaje);
    }

    public ExcavadoraHidraulica(
            int id,
            String codigoInterno,
            String marca,
            String modelo,
            int anioFabricacion,
            double horasOperacion,
            String estado,
            EmpresaMinera empresa,
            double capacidadBaldeM3,
            String trenRodaje
    ) {
        super(id, codigoInterno, marca, modelo, anioFabricacion, horasOperacion, estado, empresa);
        setCapacidadBaldeM3(capacidadBaldeM3);
        setTrenRodaje(trenRodaje);
    }

    public double getCapacidadBaldeM3() {
        return capacidadBaldeM3;
    }

    public void setCapacidadBaldeM3(double capacidadBaldeM3) {
        if (capacidadBaldeM3 < 1.5 || capacidadBaldeM3 > 45.0) {
            throw new IllegalArgumentException("La capacidad del balde debe estar entre 1.5 y 45.0 m³.");
        }
        this.capacidadBaldeM3 = capacidadBaldeM3;
    }

    public String getTrenRodaje() {
        return trenRodaje;
    }

    public void setTrenRodaje(String trenRodaje) {
        if (trenRodaje == null || trenRodaje.isBlank()) {
            throw new IllegalArgumentException("El tren de rodaje es obligatorio.");
        }
        String limpio = trenRodaje.trim();
        if (!limpio.equals(TREN_ORUGAS) && !limpio.equals(TREN_NEUMATICOS)) {
            throw new IllegalArgumentException("El tren de rodaje debe ser Orugas o Neumáticos.");
        }
        this.trenRodaje = limpio;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = 320000.0 + (18000.0 * capacidadBaldeM3);
        if (TREN_ORUGAS.equals(trenRodaje)) {
            costo += 85000.0;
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