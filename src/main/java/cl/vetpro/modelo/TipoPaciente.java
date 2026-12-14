package cl.vetpro.modelo;

public enum TipoPaciente {
    PERRO("Perro", "^PER[0-9]{4}$", "PER seguido de 4 dígitos (PER0001)", 10),
    GATO("Gato", "^GAT[0-9]{4}$", "GAT seguido de 4 dígitos (GAT0001)", 8),
    AVE("Ave", "^AVE[0-9]{3}$", "AVE seguido de 3 dígitos (AVE001)", 4);

    private final String etiqueta;
    private final String patronCodigo;
    private final String ayudaCodigo;
    private final int capacidadMaxima;

    TipoPaciente(String etiqueta, String patronCodigo, String ayudaCodigo, int capacidadMaxima) {
        this.etiqueta = etiqueta;
        this.patronCodigo = patronCodigo;
        this.ayudaCodigo = ayudaCodigo;
        this.capacidadMaxima = capacidadMaxima;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getPatronCodigo() {
        return patronCodigo;
    }

    public String getAyudaCodigo() {
        return ayudaCodigo;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public static TipoPaciente desdeEtiqueta(String etiqueta) {
        for (TipoPaciente t : values()) {
            if (t.etiqueta.equals(etiqueta)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo desconocido: " + etiqueta);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
