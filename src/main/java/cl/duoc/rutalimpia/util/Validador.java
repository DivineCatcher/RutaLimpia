package cl.duoc.rutalimpia.util;

import cl.duoc.rutalimpia.exception.ValidacionException;
import java.util.regex.Pattern;

public final class Validador {

    private static final Pattern PATRON_CONTRATANTE = Pattern.compile("^ENT-\\d{4}$");
    private static final Pattern PATRON_ORDEN = Pattern.compile("^LIM-\\d{4}$");
    private static final Pattern PATRON_EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validador() {
    }

    public static String validarNoVacio(String valor, String nombreCampo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + nombreCampo + "' es obligatorio.");
        }
        return valor.trim();
    }

    public static String validarCodigoContratante(String codigo) throws ValidacionException {
        String limpio = validarNoVacio(codigo, "Código de contratante").toUpperCase();
        if (!PATRON_CONTRATANTE.matcher(limpio).matches()) {
            throw new ValidacionException("El código de contratante debe tener el formato ENT-0000 (ej. ENT-0001).");
        }
        return limpio;
    }

    public static String validarCodigoOrden(String codigo) throws ValidacionException {
        String limpio = validarNoVacio(codigo, "Código de orden").toUpperCase();
        if (!PATRON_ORDEN.matcher(limpio).matches()) {
            throw new ValidacionException("El código de orden debe tener el formato LIM-0000 (ej. LIM-0001).");
        }
        return limpio;
    }

    public static String validarEmail(String email) throws ValidacionException {
        String limpio = validarNoVacio(email, "Correo electrónico").toLowerCase();
        if (!PATRON_EMAIL.matcher(limpio).matches()) {
            throw new ValidacionException("El correo electrónico ingresado no tiene un formato válido.");
        }
        return limpio;
    }

    public static double validarPositivo(double valor, String nombreCampo) throws ValidacionException {
        if (valor <= 0) {
            throw new ValidacionException("El campo '" + nombreCampo + "' debe ser mayor a 0.");
        }
        return valor;
    }
}
