package cl.vetpro.modelo;

import cl.vetpro.excepcion.ValidacionException;
import cl.vetpro.util.Validador;

public class Ave extends Paciente {
    private static final int COSTO_BASE = 18_000;
    private static final int COSTO_POR_10_CM = 1_500;

    private double envergaduraCm;
    private Dieta dieta;

    public Ave(String codigo, String nombre, String raza, int anioNacimiento, double pesoKg,
               Estado estado, Tutor tutor, double envergaduraCm, Dieta dieta)
            throws ValidacionException {
        super(codigo, TipoPaciente.AVE, nombre, raza, anioNacimiento, pesoKg, estado, tutor);
        this.envergaduraCm = Validador.decimalEnRango(envergaduraCm,
                "La envergadura (cm)", 0, 300);
        this.dieta = Validador.opcionObligatoria(dieta, "Dieta");
    }

    @Override
    public int calcularCostoConsulta() {
        return COSTO_BASE + COSTO_POR_10_CM * (int) (envergaduraCm / 10);
    }

    @Override
    public String resumenExamen() {
        return "Ave de " + envergaduraCm + " cm de envergadura (dieta "
                + dieta.getEtiqueta().toLowerCase() + "): plumaje, pico, alas y respiración.";
    }

    public double getEnvergaduraCm() {
        return envergaduraCm;
    }

    public void setEnvergaduraCm(double envergaduraCm) throws ValidacionException {
        this.envergaduraCm = Validador.decimalEnRango(envergaduraCm,
                "La envergadura (cm)", 0, 300);
    }

    public Dieta getDieta() {
        return dieta;
    }

    public void setDieta(Dieta dieta) throws ValidacionException {
        this.dieta = Validador.opcionObligatoria(dieta, "Dieta");
    }
}
