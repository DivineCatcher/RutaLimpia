package cl.duoc.rutalimpia.model;

public class LimpiezaVidrios extends OrdenLimpieza implements Resumible {

    private int metrosCuadrados;
    private String acceso;

    public LimpiezaVidrios(String codigo, String descripcion, int cantidadVisitas, Contratante contratante,
                           int metrosCuadrados, String acceso) {
        super(codigo, descripcion, cantidadVisitas, contratante);
        this.metrosCuadrados = metrosCuadrados;
        this.acceso = acceso;
    }

    public int getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public void setMetrosCuadrados(int metrosCuadrados) {
        this.metrosCuadrados = metrosCuadrados;
    }

    public String getAcceso() {
        return acceso;
    }

    public void setAcceso(String acceso) {
        this.acceso = acceso;
    }

    @Override
    public int calcularValor() {
        int tarifa;
        if (acceso.equalsIgnoreCase("especial")) {
            tarifa = 150;
        } else {
            tarifa = 50;
        }
        return getCantidadVisitas() * metrosCuadrados * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Limpieza de vidrios " + getCodigo()
                + ": " + metrosCuadrados + " m2, acceso " + acceso
                + ", " + getCantidadVisitas() + " visitas. Total: $" + calcularValor();
    }
}