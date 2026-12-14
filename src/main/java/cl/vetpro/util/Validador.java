package cl.vetpro.util;

import cl.vetpro.excepcion.ValidacionException;
import cl.vetpro.modelo.TipoPaciente;

import java.time.Year;
import java.util.regex.Pattern;

public final class Validador {
    public static final int ANIO_MINIMO = 1990;
    public static final double PESO_MAXIMO_KG = 120;
    private static final Pattern PATRON_RUT = Pattern.compile("^[0-9]{7,8}-[0-9Kk]$");
    private static final Pattern PATRON_TELEFONO = Pattern.compile("^[0-9]{9}$");

    private Validador() {
    }

    private static String formatear(double numero) {
        return numero == Math.floor(numero) ? String.valueOf((long) numero) : String.valueOf(numero);
    }

    public static int anioActual() {
        return Year.now().getValue();
    }

    public static String textoObligatorio(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    public static <T> T opcionObligatoria(T valor, String campo) throws ValidacionException {
        if (valor == null) {
            throw new ValidacionException("Debe seleccionar una opción en " + campo + ".");
        }
        return valor;
    }

    public static int enteroEnRango(int valor, String campo, int minimo, int maximo)
            throws ValidacionException {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException(
                    campo + " debe estar entre " + minimo + " y " + maximo + ".");
        }
        return valor;
    }

    public static int enteroEnRango(String texto, String campo, int minimo, int maximo)
            throws ValidacionException {
        String limpio = textoObligatorio(texto, campo);
        try {
            return enteroEnRango(Integer.parseInt(limpio), campo, minimo, maximo);
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + " debe ser un número entero válido.");
        }
    }

    public static double decimalEnRango(double valor, String campo, double minimoExclusivo,
                                        double maximo) throws ValidacionException {
        if (valor <= minimoExclusivo || valor > maximo) {
            throw new ValidacionException(campo + " debe ser mayor que "
                    + formatear(minimoExclusivo) + " y hasta " + formatear(maximo) + ".");
        }
        return valor;
    }

    public static double decimalEnRango(String texto, String campo, double minimoExclusivo,
                                        double maximo) throws ValidacionException {
        String limpio = textoObligatorio(texto, campo).replace(',', '.');
        try {
            return decimalEnRango(Double.parseDouble(limpio), campo, minimoExclusivo, maximo);
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + " debe ser un número válido (ej: 12.5).");
        }
    }

    public static int anioNacimiento(int anio) throws ValidacionException {
        return enteroEnRango(anio, "El año de nacimiento", ANIO_MINIMO, anioActual());
    }

    public static double pesoKg(double peso) throws ValidacionException {
        return decimalEnRango(peso, "El peso (kg)", 0, PESO_MAXIMO_KG);
    }

    public static double pesoKg(String texto) throws ValidacionException {
        return decimalEnRango(texto, "El peso (kg)", 0, PESO_MAXIMO_KG);
    }

    public static String codigo(String codigo, TipoPaciente tipo) throws ValidacionException {
        String limpio = textoObligatorio(codigo, "Código de ficha").toUpperCase();
        if (!limpio.matches(tipo.getPatronCodigo())) {
            throw new ValidacionException("El código de ficha de " + tipo.getEtiqueta()
                    + " debe ser " + tipo.getAyudaCodigo() + ".");
        }
        return limpio;
    }

    public static String rut(String rut) throws ValidacionException {
        String limpio = textoObligatorio(rut, "RUT").toUpperCase();
        if (!PATRON_RUT.matcher(limpio).matches()) {
            throw new ValidacionException(
                    "El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
        return limpio;
    }

    public static String telefono(String telefono) throws ValidacionException {
        String limpio = textoObligatorio(telefono, "Teléfono");
        if (!PATRON_TELEFONO.matcher(limpio).matches()) {
            throw new ValidacionException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        }
        return limpio;
    }
}
