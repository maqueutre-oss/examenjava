package cl.duoc.brumaaustral.model;

/** Tipos de molienda del café molido (lista cerrada). */
public enum TipoMolienda {
    ESPRESSO("Espresso"),
    FILTRADO("Filtrado"),
    PRENSA_FRANCESA("Prensa francesa"),
    MOKA("Moka");

    private final String nombre;

    TipoMolienda(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
