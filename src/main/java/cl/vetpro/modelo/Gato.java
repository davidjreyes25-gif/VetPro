package cl.vetpro.modelo;

import cl.vetpro.excepcion.ValidacionException;
import cl.vetpro.util.Validador;

public class Gato extends Paciente {
    private static final int COSTO_BASE = 22_000;
    private static final int RECARGO_PELO_LARGO = 5_000;
    private static final int RECARGO_SIN_PELO = 7_000;

    private Pelaje pelaje;
    private boolean esterilizado;

    public Gato(String codigo, String nombre, String raza, int anioNacimiento, double pesoKg,
                Estado estado, Tutor tutor, Pelaje pelaje, boolean esterilizado)
            throws ValidacionException {
        super(codigo, TipoPaciente.GATO, nombre, raza, anioNacimiento, pesoKg, estado, tutor);
        this.pelaje = Validador.opcionObligatoria(pelaje, "Pelaje");
        this.esterilizado = esterilizado;
    }

    @Override
    public int calcularCostoConsulta() {
        return switch (pelaje) {
            case LARGO -> COSTO_BASE + RECARGO_PELO_LARGO;
            case SIN_PELO -> COSTO_BASE + RECARGO_SIN_PELO;
            case CORTO -> COSTO_BASE;
        };
    }

    @Override
    public String resumenExamen() {
        return "Gato de pelo " + pelaje.getEtiqueta().toLowerCase()
                + (esterilizado ? " (esterilizado)" : " (sin esterilizar)")
                + ": peso, dentadura, riñones, pelaje y control de parásitos.";
    }

    public Pelaje getPelaje() {
        return pelaje;
    }

    public void setPelaje(Pelaje pelaje) throws ValidacionException {
        this.pelaje = Validador.opcionObligatoria(pelaje, "Pelaje");
    }

    public boolean isEsterilizado() {
        return esterilizado;
    }

    public void setEsterilizado(boolean esterilizado) {
        this.esterilizado = esterilizado;
    }
}
