package cl.duoc.rutalimpia.model;

import cl.duoc.rutalimpia.exception.ValidacionException;
import cl.duoc.rutalimpia.util.Validador;

public class LimpiezaVidrios extends OrdenLimpieza implements Resumible {

    private int metrosCuadrados;
    private String acceso;

    public LimpiezaVidrios(String codigo, String descripcion, int cantidadVisitas,
                           Contratante contratante, int metrosCuadrados, String acceso)
            throws ValidacionException {
        super(codigo, descripcion, cantidadVisitas, contratante);
        setMetrosCuadrados(metrosCuadrados);
        setAcceso(acceso);
    }

    public int getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public void setMetrosCuadrados(int metrosCuadrados) throws ValidacionException {
        if (metrosCuadrados < 1 || metrosCuadrados > 500) {
            throw new ValidacionException("Los metros cuadrados deben estar entre 1 y 500.");
        }
        this.metrosCuadrados = metrosCuadrados;
    }

    public String getAcceso() {
        return acceso;
    }

    public void setAcceso(String acceso) throws ValidacionException {
        String limpio = Validador.validarNoVacio(acceso, "Acceso").toLowerCase();
        if (!limpio.equals("normal") && !limpio.equals("especial")) {
            throw new ValidacionException("El acceso debe ser 'normal' o 'especial'.");
        }
        this.acceso = limpio;
    }

    @Override
    public int calcularValor() {
        int tarifa;
        if (acceso.equals("especial")) {
            tarifa = 150;
        } else {
            tarifa = 50;
        }
        return getCantidadVisitas() * metrosCuadrados * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Limpieza de vidrios " + getCodigo()
                + " para " + getContratante().getNombre()
                + ": " + metrosCuadrados + " m2, acceso " + acceso
                + ", " + getCantidadVisitas() + " visitas. Total: $" + calcularValor();
    }
}