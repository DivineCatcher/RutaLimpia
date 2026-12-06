package cl.duoc.rutalimpia.dao;

import cl.duoc.rutalimpia.model.OrdenLimpieza;

import java.sql.SQLException;
import java.util.List;

public interface OrdenLimpiezaDAO {

    List<OrdenLimpieza> listar() throws SQLException;

    OrdenLimpieza buscarPorCodigo(String codigo) throws SQLException;

    boolean insertar(OrdenLimpieza orden) throws SQLException;

    boolean actualizar(OrdenLimpieza orden) throws SQLException;

    boolean eliminar(String codigo) throws SQLException;
}