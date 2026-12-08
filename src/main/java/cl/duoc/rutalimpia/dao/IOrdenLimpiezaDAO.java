package cl.duoc.rutalimpia.dao;

import cl.duoc.rutalimpia.exception.RutaLimpiaException;
import cl.duoc.rutalimpia.model.OrdenLimpieza;

import java.util.List;
import java.util.Optional;

public interface IOrdenLimpiezaDAO {
    void guardar(OrdenLimpieza orden) throws RutaLimpiaException;
    boolean actualizar(OrdenLimpieza orden) throws RutaLimpiaException;
    boolean eliminar(String codigo) throws RutaLimpiaException;
    Optional<OrdenLimpieza> buscarPorCodigo(String codigo) throws RutaLimpiaException;
    List<OrdenLimpieza> listarPorContratante(String codigoContratante) throws RutaLimpiaException;
    List<OrdenLimpieza> listarTodas() throws RutaLimpiaException;
}
