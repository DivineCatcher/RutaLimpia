package cl.duoc.rutalimpia.model;

import cl.duoc.rutalimpia.exception.ValidacionException;
import cl.duoc.rutalimpia.util.Validador;

public class LimpiezaTapices extends OrdenLimpieza implements Resumible {

    private String material;
    private String tratamiento;

    public LimpiezaTapices(String codigo, String descripcion, int cantidadVisitas,
                           Contratante contratante, String material, String tratamiento)
            throws ValidacionException {
        super(codigo, descripcion, cantidadVisitas, contratante);
        setMaterial(material);
        setTratamiento(tratamiento);
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) throws ValidacionException {
        String limpio = Validador.validarNoVacio(material, "Material").toLowerCase();
        if (!limpio.equals("tela") && !limpio.equals("cuero")) {
            throw new ValidacionException("El material debe ser 'tela' o 'cuero'.");
        }
        this.material = limpio;
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(String tratamiento) throws ValidacionException {
        String limpio = Validador.validarNoVacio(tratamiento, "Tratamiento").toLowerCase();
        if (!limpio.equals("normal") && !limpio.equals("profundo")) {
            throw new ValidacionException("El tratamiento debe ser 'normal' o 'profundo'.");
        }
        this.tratamiento = limpio;
    }

    @Override
    public int calcularValor() {
        int tarifaMaterial;
        if (material.equals("cuero")) {
            tarifaMaterial = 3500;
        } else {
            tarifaMaterial = 2000;
        }

        int recargo;
        if (tratamiento.equals("profundo")) {
            recargo = 500;
        } else {
            recargo = 0;
        }

        return getCantidadVisitas() * (tarifaMaterial + recargo);
    }

    @Override
    public String obtenerResumen() {
        return "Limpieza de tapices " + getCodigo()
                + " para " + getContratante().getNombre()
                + ": material " + material + ", tratamiento " + tratamiento
                + ", " + getCantidadVisitas() + " visitas. Total: $" + calcularValor();
    }
}