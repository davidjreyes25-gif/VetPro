package cl.vetpro.modelo;

import cl.vetpro.excepcion.ValidacionException;
import cl.vetpro.util.Validador;

public abstract class Paciente implements Examinable {
    private final String codigo;
    private final TipoPaciente tipo;
    private String nombre;
    private String raza;
    private int anioNacimiento;
    private double pesoKg;
    private Estado estado;
    private Tutor tutor;

    protected Paciente(String codigo, TipoPaciente tipo, String nombre, String raza,
                       int anioNacimiento, double pesoKg, Estado estado, Tutor tutor)
            throws ValidacionException {
        this.tipo = tipo;
        this.codigo = Validador.codigo(codigo, tipo);
        this.nombre = Validador.textoObligatorio(nombre, "Nombre");
        this.raza = Validador.textoObligatorio(raza, "Raza");
        this.anioNacimiento = Validador.anioNacimiento(anioNacimiento);
        this.pesoKg = Validador.pesoKg(pesoKg);
        this.estado = Validador.opcionObligatoria(estado, "Estado");
        this.tutor = Validador.opcionObligatoria(tutor, "Tutor");
    }

    public abstract int calcularCostoConsulta();

    public String getCodigo() {
        return codigo;
    }

    public TipoPaciente getTipo() {
        return tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        this.nombre = Validador.textoObligatorio(nombre, "Nombre");
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) throws ValidacionException {
        this.raza = Validador.textoObligatorio(raza, "Raza");
    }

    public int getAnioNacimiento() {
        return anioNacimiento;
    }

    public void setAnioNacimiento(int anioNacimiento) throws ValidacionException {
        this.anioNacimiento = Validador.anioNacimiento(anioNacimiento);
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) throws ValidacionException {
        this.pesoKg = Validador.pesoKg(pesoKg);
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) throws ValidacionException {
        this.estado = Validador.opcionObligatoria(estado, "Estado");
    }

    public Tutor getTutor() {
        return tutor;
    }

    public void setTutor(Tutor tutor) throws ValidacionException {
        this.tutor = Validador.opcionObligatoria(tutor, "Tutor");
    }

    @Override
    public String toString() {
        return tipo.getEtiqueta() + " " + codigo + " (" + nombre + ", " + raza + ")";
    }
}
