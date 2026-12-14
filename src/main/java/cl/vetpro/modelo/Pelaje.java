package cl.vetpro.modelo;

public enum Pelaje {
    CORTO("Corto"),
    LARGO("Largo"),
    SIN_PELO("Sin pelo");

    private final String etiqueta;

    Pelaje(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static Pelaje desdeEtiqueta(String etiqueta) {
        for (Pelaje x : values()) {
            if (x.etiqueta.equals(etiqueta)) {
                return x;
            }
        }
        throw new IllegalArgumentException("Pelaje desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
