package cl.duoc.brumaaustral.model;

/** Niveles de tueste del café en grano (lista cerrada). */
public enum NivelTueste {
    CLARO("Claro"),
    MEDIO("Medio"),
    OSCURO("Oscuro");

    private final String nombre;

    NivelTueste(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
