package cl.vetpro.modelo;

import cl.vetpro.excepcion.ValidacionException;
import cl.vetpro.util.Validador;

public class Tutor {
    private final String rut;
    private String nombreCompleto;
    private String telefono;

    public Tutor(String rut, String nombreCompleto, String telefono) throws ValidacionException {
        this.rut = Validador.rut(rut);
        this.nombreCompleto = Validador.textoObligatorio(nombreCompleto, "Nombre completo");
        this.telefono = Validador.telefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        this.nombreCompleto = Validador.textoObligatorio(nombreCompleto, "Nombre completo");
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) throws ValidacionException {
        this.telefono = Validador.telefono(telefono);
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
