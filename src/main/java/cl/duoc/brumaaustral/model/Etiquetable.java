package cl.duoc.brumaaustral.model;

/**
 * Comportamiento común (C3): etiquetado y estimación de preparación.
 * Lo comparten los tres tipos de pedido; cada uno lo implementa a su manera.
 */
public interface Etiquetable {

    /** Genera el detalle técnico de empaque que va en la etiqueta del pedido. */
    String generarEtiqueta();

    /** Calcula los minutos estimados que toma preparar el pedido. */
    int calcularMinutosPreparacion();
}
