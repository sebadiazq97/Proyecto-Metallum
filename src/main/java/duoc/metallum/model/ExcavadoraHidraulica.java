import duoc.metallum.model.MaquinariaMinera;
import duoc.metallum.model.EmpresaMinera;

package duoc.metallum.model;

/**
 * Subtipo de maquinaria: Excavadora Hidráulica.
 */
public class ExcavadoraHidraulica extends MaquinariaMinera {

    public static final String TIPO = "Excavadora Hidráulica";
    public static final String RODAJE_ORUGAS = "Orugas";
    public static final String RODAJE_NEUMATICOS = "Neumáticos";

    private static final double COSTO_BASE = 320000;
    private static final double VALOR_POR_M3 = 18000;
    private static final double RECARGO_ORUGAS = 85000;
    private static final int INTERVALO_INSPECCION_HORAS = 500;
    private static final int UMBRAL_URGENCIA_HORAS = 50;

    private double capacidadBaldeM3;
    private String trenRodaje;

    public ExcavadoraHidraulica(String codigoInterno, String marca, String modelo,
                                int anioFabricacion, double horasOperacion, EmpresaMinera empresa,
                                double capacidadBaldeM3, String trenRodaje) {
        super(codigoInterno, marca, modelo, anioFabricacion, horasOperacion, empresa);
        setCapacidadBaldeM3(capacidadBaldeM3);
        setTrenRodaje(trenRodaje);
    }

    public ExcavadoraHidraulica(int id, String codigoInterno, String marca, String modelo,
                                int anioFabricacion, double horasOperacion, String estado,
                                EmpresaMinera empresa, double capacidadBaldeM3, String trenRodaje) {
        super(id, codigoInterno, marca, modelo, anioFabricacion, horasOperacion, estado, empresa);
        setCapacidadBaldeM3(capacidadBaldeM3);
        setTrenRodaje(trenRodaje);
    }

    public double getCapacidadBaldeM3() {
        return capacidadBaldeM3;
    }

    public void setCapacidadBaldeM3(double capacidadBaldeM3) {
        if (capacidadBaldeM3 < 1.5 || capacidadBaldeM3 > 45) {
            throw new IllegalArgumentException("La capacidad del balde debe estar entre 1,5 y 45 m³.");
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
        if (!limpio.equals(RODAJE_ORUGAS) && !limpio.equals(RODAJE_NEUMATICOS)) {
            throw new IllegalArgumentException("Tren de rodaje no válido. Debe ser Orugas o Neumáticos.");
        }
        this.trenRodaje = limpio;

    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = COSTO_BASE + (VALOR_POR_M3 * capacidadBaldeM3);
        if (RODAJE_ORUGAS.equals(trenRodaje)) {
            costo += RECARGO_ORUGAS;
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

