package cl.duoc.rutalimpia.model;

import cl.duoc.rutalimpia.exception.ValidacionException;
import cl.duoc.rutalimpia.util.Validador;

public abstract class OrdenLimpieza {

    private final String codigo;
    private String descripcion;
    private int cantidadVisitas;
    private String estado;
    private Contratante contratante;

    public OrdenLimpieza(String codigo, String descripcion, int cantidadVisitas,
                         Contratante contratante) throws ValidacionException {
        this.codigo = Validador.validarCodigoOrden(codigo);
        setDescripcion(descripcion);
        setCantidadVisitas(cantidadVisitas);
        setContratante(contratante);
        this.estado = "Pendiente";
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) throws ValidacionException {
        this.descripcion = Validador.validarNoVacio(descripcion, "Descripción");
    }

    public int getCantidadVisitas() {
        return cantidadVisitas;
    }

    public void setCantidadVisitas(int cantidadVisitas) throws ValidacionException {
        if (cantidadVisitas < 1 || cantidadVisitas > 100) {
            throw new ValidacionException("La cantidad de visitas debe estar entre 1 y 100.");
        }
        this.cantidadVisitas = cantidadVisitas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Contratante getContratante() {
        return contratante;
    }

    public void setContratante(Contratante contratante) throws ValidacionException {
        if (contratante == null) {
            throw new ValidacionException("La orden debe tener un contratante asociado.");
        }
        this.contratante = contratante;
    }

    public abstract int calcularValor();
}