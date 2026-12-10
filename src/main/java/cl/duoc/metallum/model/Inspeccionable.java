package cl.duoc.metallum.model;

/**
 * Para Contrato de inspección preventiva para la maquinaria minera.
 */
public interface Inspeccionable {

    boolean requiereMantencionUrgente();

    int calcularHorasRestantesMantencion();
}