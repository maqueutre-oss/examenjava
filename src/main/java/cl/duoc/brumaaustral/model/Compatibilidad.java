package cl.duoc.brumaaustral.model;

/** Sistemas compatibles con las cápsulas (lista cerrada). */
public enum Compatibilidad {
    NESPRESSO("Nespresso"),
    DOLCE_GUSTO("Dolce Gusto"),
    COMPOSTABLE_PRO("Compostable Pro");

    private final String nombre;

    Compatibilidad(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
