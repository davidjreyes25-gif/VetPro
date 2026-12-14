package cl.vetpro.modelo;

public enum Dieta {
    GRANIVORA("Granívora"),
    FRUGIVORA("Frugívora"),
    INSECTIVORA("Insectívora");

    private final String etiqueta;

    Dieta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static Dieta desdeEtiqueta(String etiqueta) {
        for (Dieta x : values()) {
            if (x.etiqueta.equals(etiqueta)) {
                return x;
            }
        }
        throw new IllegalArgumentException("Dieta desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
