package cl.duoc.rutalimpia.model;

public class LimpiezaTapices extends OrdenLimpieza implements Resumible {

    private String material;
    private String tratamiento;

    public LimpiezaTapices(String codigo, String descripcion, int cantidadVisitas, Contratante contratante,
                           String material, String tratamiento) {
        super(codigo, descripcion, cantidadVisitas, contratante);
        this.material = material;
        this.tratamiento = tratamiento;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(String tratamiento) {
        this.tratamiento = tratamiento;
    }

    @Override
    public int calcularValor() {
        int tarifaMaterial;
        if (material.equalsIgnoreCase("cuero")) {
            tarifaMaterial = 3500;
        } else {
            tarifaMaterial = 2000;
        }

        int recargo;
        if (tratamiento.equalsIgnoreCase("profundo")) {
            recargo = 500;
        } else {
            recargo = 0;
        }

        return getCantidadVisitas() * (tarifaMaterial + recargo);
    }

    @Override
    public String obtenerResumen() {
        return "Limpieza de tapices " + getCodigo()
                + ": material " + material + ", tratamiento " + tratamiento
                + ", " + getCantidadVisitas() + " visitas. Total: $" + calcularValor();
    }
}