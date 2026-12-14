package cl.vetpro.modelo;

public enum Tamano {
    PEQUENO("Pequeño"),
    MEDIANO("Mediano"),
    GRANDE("Grande");

    private final String etiqueta;

    Tamano(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static Tamano desdeEtiqueta(String etiqueta) {
        for (Tamano x : values()) {
            if (x.etiqueta.equals(etiqueta)) {
                return x;
            }
        }
        throw new IllegalArgumentException("Tamaño desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
