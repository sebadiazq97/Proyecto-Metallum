package cl.duoc.metallum.model;

/**
 * Perforadora minera. Intervalo de inspección: 250 horas.
 */
public class Perforadora extends MaquinariaMinera {

    public static final String TIPO = "Perforadora";
    public static final String SISTEMA_ROTATIVA = "Rotativa";
    public static final String SISTEMA_ROTOPERCUSION = "Rotopercusión";
    public static final int INTERVALO_INSPECCION_HORAS = 250;

    private int diametroPulgadas;
    private String sistemaPerforacion;

    public Perforadora(
            String codigoInterno,
            String marca,
            String modelo,
            int anioFabricacion,
            double horasOperacion,
            EmpresaMinera empresa,
            int diametroPulgadas,
            String sistemaPerforacion
    ) {
        super(codigoInterno, marca, modelo, anioFabricacion, horasOperacion, empresa);
        setDiametroPulgadas(diametroPulgadas);
        setSistemaPerforacion(sistemaPerforacion);
    }

    public Perforadora(
            int id,
            String codigoInterno,
            String marca,
            String modelo,
            int anioFabricacion,
            double horasOperacion,
            String estado,
            EmpresaMinera empresa,
            int diametroPulgadas,
            String sistemaPerforacion
    ) {
        super(id, codigoInterno, marca, modelo, anioFabricacion, horasOperacion, estado, empresa);
        setDiametroPulgadas(diametroPulgadas);
        setSistemaPerforacion(sistemaPerforacion);
    }

    public int getDiametroPulgadas() {
        return diametroPulgadas;
    }

    public void setDiametroPulgadas(int diametroPulgadas) {
        if (diametroPulgadas < 4 || diametroPulgadas > 16) {
            throw new IllegalArgumentException("El diámetro de perforación debe estar entre 4 y 16 pulgadas.");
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
            throw new IllegalArgumentException("El sistema de perforación debe ser Rotativa o Rotopercusión.");
        }
        this.sistemaPerforacion = limpio;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantencion() {
        double costo = 280000.0 + (25000.0 * diametroPulgadas);
        if (SISTEMA_ROTOPERCUSION.equals(sistemaPerforacion)) {
            costo += 95000.0;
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