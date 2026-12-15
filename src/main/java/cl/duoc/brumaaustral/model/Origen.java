package cl.duoc.brumaaustral.model;

/**
 * Países de origen del café (lista cerrada).
 * El id coincide con la tabla origen de la base de datos.
 */
public enum Origen {
    COLOMBIA(1, "Colombia"),
    BRASIL(2, "Brasil"),
    ETIOPIA(3, "Etiopía"),
    PERU(4, "Perú"),
    GUATEMALA(5, "Guatemala");

    private final int id;
    private final String nombre;

    Origen(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public static Origen desdeId(int id) {
        for (Origen origen : values()) {
            if (origen.id == id) {
                return origen;
            }
        }
        throw new IllegalArgumentException("No existe un origen con id " + id);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
