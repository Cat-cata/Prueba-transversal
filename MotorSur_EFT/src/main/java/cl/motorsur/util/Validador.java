package cl.motorsur.util;

import cl.motorsur.model.TipoVehiculo;

import java.util.List;
import java.util.regex.Pattern;

public final class Validador {
    private static final Pattern RUT = Pattern.compile("\\d{7,8}-[0-9K]");
    private static final Pattern TELEFONO = Pattern.compile("\\d{9}");
    private static final Pattern PATENTE_4L_2D = Pattern.compile("[A-Z]{4}\\d{2}");
    private static final Pattern PATENTE_2L_4D = Pattern.compile("[A-Z]{2}\\d{4}");
    private static final Pattern PATENTE_3L_2D = Pattern.compile("[A-Z]{3}\\d{2}");

    private Validador() {}

    public static String texto(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("Falta completar " + campo + ".");
        }
        return valor.trim();
    }

    public static <T> T obligatorio(T valor, String campo) throws ValidacionException {
        if (valor == null) throw new ValidacionException("Selecciona " + campo + ".");
        return valor;
    }

    public static int entero(String valor, String campo, int min, int max) throws ValidacionException {
        String t = texto(valor, campo);
        int n;
        try {
            n = Integer.parseInt(t);
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + " debe ser un número entero.");
        }
        if (n < min || n > max) {
            throw new ValidacionException(campo + " debe estar entre " + min + " y " + max + ".");
        }
        return n;
    }

    public static double decimal(String valor, String campo, double min, double max) throws ValidacionException {
        String t = texto(valor, campo).replace(',', '.');
        double n;
        try {
            n = Double.parseDouble(t);
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + " debe ser un número.");
        }
        if (n < min || n > max) {
            throw new ValidacionException(campo + " debe estar entre " + min + " y " + max + ".");
        }
        return n;
    }

    public static String opcion(String valor, String campo, List<String> opciones) throws ValidacionException {
        if (valor == null || !opciones.contains(valor)) {
            throw new ValidacionException("Selecciona una opción válida para " + campo + ".");
        }
        return valor;
    }

    public static String patente(String valor, TipoVehiculo tipo) throws ValidacionException {
        String p = texto(valor, "la patente").toUpperCase();
        if (tipo == TipoVehiculo.MOTOCICLETA) {
            if (!PATENTE_3L_2D.matcher(p).matches()) {
                throw new ValidacionException("La patente de motocicleta debe tener tres letras y dos dígitos (ej. BCD12).");
            }
        } else if (!PATENTE_4L_2D.matcher(p).matches() && !PATENTE_2L_4D.matcher(p).matches()) {
            throw new ValidacionException("La patente debe tener cuatro letras y dos dígitos (BCDF12) o dos letras y cuatro dígitos (AB1234).");
        }
        return p;
    }

    public static String rut(String valor) throws ValidacionException {
        String r = texto(valor, "el RUT").toUpperCase();
        if (!RUT.matcher(r).matches()) {
            throw new ValidacionException("El RUT debe tener el formato 12345678-9 (sin puntos).");
        }
        return r;
    }

    public static String telefono(String valor) throws ValidacionException {
        String t = texto(valor, "el teléfono");
        if (!TELEFONO.matcher(t).matches()) {
            throw new ValidacionException("El teléfono debe tener 9 dígitos.");
        }
        return t;
    }
}
