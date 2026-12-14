package cl.vetpro.modelo;

import cl.vetpro.excepcion.ValidacionException;
import cl.vetpro.util.Validador;

public class Perro extends Paciente {
    private static final int COSTO_BASE = 25_000;
    private static final int RECARGO_GRANDE = 10_000;
    private static final int RECARGO_SIN_VACUNAS = 6_000;

    private Tamano tamano;
    private int vacunas;

    public Perro(String codigo, String nombre, String raza, int anioNacimiento, double pesoKg,
                 Estado estado, Tutor tutor, Tamano tamano, int vacunas)
            throws ValidacionException {
        super(codigo, TipoPaciente.PERRO, nombre, raza, anioNacimiento, pesoKg, estado, tutor);
        this.tamano = Validador.opcionObligatoria(tamano, "Tamaño");
        this.vacunas = Validador.enteroEnRango(vacunas, "La cantidad de vacunas", 0, 15);
    }

    @Override
    public int calcularCostoConsulta() {
        int costo = COSTO_BASE;
        if (tamano == Tamano.GRANDE) {
            costo += RECARGO_GRANDE;
        }
        if (vacunas == 0) {
            costo += RECARGO_SIN_VACUNAS;
        }
        return costo;
    }

    @Override
    public String resumenExamen() {
        return "Perro " + tamano.getEtiqueta().toLowerCase() + " con " + vacunas
                + " vacunas: peso, dentadura, piel, desparasitación y esquema de vacunas.";
    }

    public Tamano getTamano() {
        return tamano;
    }

    public void setTamano(Tamano tamano) throws ValidacionException {
        this.tamano = Validador.opcionObligatoria(tamano, "Tamaño");
    }

    public int getVacunas() {
        return vacunas;
    }

    public void setVacunas(int vacunas) throws ValidacionException {
        this.vacunas = Validador.enteroEnRango(vacunas, "La cantidad de vacunas", 0, 15);
    }
}
