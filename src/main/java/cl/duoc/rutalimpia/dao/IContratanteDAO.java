package cl.duoc.rutalimpia.dao;

import cl.duoc.rutalimpia.exception.RutaLimpiaException;
import cl.duoc.rutalimpia.model.Contratante;

import java.util.List;
import java.util.Optional;

public interface IContratanteDAO {
    void guardar(Contratante contratante) throws RutaLimpiaException;
    Optional<Contratante> buscarPorCodigo(String codigo) throws RutaLimpiaException;
    List<Contratante> listarTodos() throws RutaLimpiaException;
}