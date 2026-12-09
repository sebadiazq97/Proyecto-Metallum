package cl.douc.metallum.model;

/**
 * Contrato común de inspección técnica para la maquinaria minera.
 * No define atributos de instancia ni constructores; será implementado
 * por las subclases de maquinaria para reportar urgencia y horas restantes.
 */
public interface Inspeccionable {

    boolean requiereMantencionUrgente();

    int calcularHorasRestantesMantencion();
}