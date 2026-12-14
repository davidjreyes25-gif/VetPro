package cl.vetpro.modelo;

public enum Estado {
    INGRESADO("Ingresado"),
    EN_TRATAMIENTO("En tratamiento"),
    RECUPERADO("Recuperado"),
    DADO_DE_ALTA("Dado de alta");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static Estado inicial() {
        return values()[0];
    }

    public static Estado desdeEtiqueta(String etiqueta) {
        for (Estado e : values()) {
            if (e.etiqueta.equals(etiqueta)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
