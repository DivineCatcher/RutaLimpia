package cl.duoc.rutalimpia.repository;

import cl.duoc.rutalimpia.dao.IContratanteDAO;
import cl.duoc.rutalimpia.dao.IOrdenLimpiezaDAO;
import cl.duoc.rutalimpia.exception.EntidadDuplicadaException;
import cl.duoc.rutalimpia.exception.RutaLimpiaException;
import cl.duoc.rutalimpia.exception.ValidacionException;
import cl.duoc.rutalimpia.model.Contratante;
import cl.duoc.rutalimpia.model.OrdenLimpieza;

import java.util.ArrayList;
import java.util.List;

public class OrdenRepository {

    private static final int MAXIMO_ORDENES_POR_CONTRATANTE = 5;

    private final IOrdenLimpiezaDAO ordenDAO;
    private final IContratanteDAO contratanteDAO;

    public OrdenRepository(IOrdenLimpiezaDAO ordenDAO, IContratanteDAO contratanteDAO) {
        this.ordenDAO = ordenDAO;
        this.contratanteDAO = contratanteDAO;
    }

    public List<OrdenLimpieza> listarOrdenes() throws RutaLimpiaException {
        return ordenDAO.listarTodas();
    }

    public List<Contratante> listarContratantes() throws RutaLimpiaException {
        return contratanteDAO.listarTodos();
    }

    public void registrarOrden(OrdenLimpieza orden) throws RutaLimpiaException {
        if (ordenDAO.buscarPorCodigo(orden.getCodigo()).isPresent()) {
            throw new EntidadDuplicadaException("Ya existe una orden con el código " + orden.getCodigo() + ".");
        }
        asegurarContratante(orden.getContratante());
        validarLimiteR2(orden.getContratante());
        ordenDAO.guardar(orden);
    }

    public void actualizarOrden(OrdenLimpieza orden, Contratante contratanteAnterior) throws RutaLimpiaException {
        Contratante contratanteNuevo = orden.getContratante();
        if (!contratanteNuevo.equals(contratanteAnterior)) {
            asegurarContratante(contratanteNuevo);
            validarLimiteR2(contratanteNuevo);
        }
        if (!ordenDAO.actualizar(orden)) {
            throw new RutaLimpiaException("No se encontró la orden " + orden.getCodigo() + " para actualizarla.");
        }
    }

    public void eliminarOrden(String codigo) throws RutaLimpiaException {
        if (!ordenDAO.eliminar(codigo)) {
            throw new RutaLimpiaException("No se encontró la orden " + codigo + " para eliminarla.");
        }
    }

    public List<OrdenLimpieza> buscar(List<OrdenLimpieza> ordenes, String texto) {
        String filtro = texto == null ? "" : texto.trim().toLowerCase();
        List<OrdenLimpieza> resultado = new ArrayList<>();
        for (OrdenLimpieza orden : ordenes) {
            boolean coincideCodigo = orden.getCodigo().toLowerCase().contains(filtro);
            boolean coincideNombre = orden.getContratante().getNombre().toLowerCase().contains(filtro);
            if (coincideCodigo || coincideNombre) {
                resultado.add(orden);
            }
        }
        return resultado;
    }

    public List<OrdenLimpieza> buscar(List<OrdenLimpieza> ordenes, Contratante contratante) {
        List<OrdenLimpieza> resultado = new ArrayList<>();
        for (OrdenLimpieza orden : ordenes) {
            if (orden.getContratante().equals(contratante)) {
                resultado.add(orden);
            }
        }
        return resultado;
    }

    private void asegurarContratante(Contratante contratante) throws RutaLimpiaException {
        if (contratanteDAO.buscarPorCodigo(contratante.getCodigo()).isEmpty()) {
            contratanteDAO.guardar(contratante);
        }
    }

    private void validarLimiteR2(Contratante contratante) throws RutaLimpiaException {
        int cantidad = ordenDAO.listarPorContratante(contratante.getCodigo()).size();
        if (cantidad >= MAXIMO_ORDENES_POR_CONTRATANTE) {
            throw new ValidacionException("El contratante " + contratante.getNombre() + " ya tiene "
                    + MAXIMO_ORDENES_POR_CONTRATANTE + " solicitudes registradas. No se pueden agregar más.");
        }
    }
}