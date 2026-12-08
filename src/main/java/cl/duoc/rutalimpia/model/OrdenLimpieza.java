package cl.duoc.rutalimpia.model;

public abstract class OrdenLimpieza {

    private final String codigo;
    private String descripcion;
    private int cantidadVisitas;
    private String estado;
    private Contratante contratante;// ← antes era EstadoOrden

    public OrdenLimpieza(String codigo, String descripcion, int cantidadVisitas, Contratante contratante) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadVisitas = cantidadVisitas;
        this.estado = "Pendiente";
        this.contratante = contratante;// ← antes era EstadoOrden.PENDIENTE
    }

    public String getCodigo() { return codigo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getCantidadVisitas() { return cantidadVisitas; }
    public void setCantidadVisitas(int cantidadVisitas) { this.cantidadVisitas = cantidadVisitas; }

    public String getEstado() { return estado; }                       // ← String
    public void setEstado(String estado) { this.estado = estado; }     // ← String

    public Contratante getContratante() { return contratante; }
    public void setContratante(Contratante contratante) { this.contratante = contratante; }

    public abstract int calcularValor();
}