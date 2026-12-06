package cl.duoc.rutalimpia.model;
import cl.duoc.rutalimpia.exception.ValidacionException;
import cl.duoc.rutalimpia.util.Validador;
import java.util.Objects;

public class Contratante {
    private String codigo;
    private String nombre;
    private String correo;

    public Contratante(String codigo, String nombre, String correo) throws ValidacionException{
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws ValidacionException {
        this.codigo = Validador.validarCodigoContratante(codigo);
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws ValidacionException {
        this.nombre = Validador.validarNoVacio(nombre, "Nombre");
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) throws ValidacionException {
        this.correo = Validador.validarEmail(correo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + correo + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Contratante that)) return false;
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
