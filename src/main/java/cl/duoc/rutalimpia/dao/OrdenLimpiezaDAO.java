package cl.duoc.rutalimpia.dao;

import cl.duoc.rutalimpia.exception.EntidadDuplicadaException;
import cl.duoc.rutalimpia.exception.RutaLimpiaException;
import cl.duoc.rutalimpia.model.Contratante;
import cl.duoc.rutalimpia.model.LimpiezaTapices;
import cl.duoc.rutalimpia.model.LimpiezaVidrios;
import cl.duoc.rutalimpia.model.OrdenLimpieza;
import cl.duoc.rutalimpia.util.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrdenLimpiezaDAO implements IOrdenLimpiezaDAO {

    private static final String SELECT_BASE = """
            SELECT o.codigo, o.tipo_orden, o.descripcion, o.cantidad_visitas, o.estado,
                   o.metros_cuadrados, o.acceso, o.material, o.tratamiento,
                   c.codigo AS c_codigo, c.nombre AS c_nombre, c.correo AS c_correo
            FROM orden_limpieza o
            INNER JOIN contratante c ON o.contratante_codigo = c.codigo
            """;

    @Override
    public void guardar(OrdenLimpieza orden) throws RutaLimpiaException {
        String sql = """
                INSERT INTO orden_limpieza
                (codigo, tipo_orden, descripcion, cantidad_visitas, estado, contratante_codigo,
                 metros_cuadrados, acceso, material, tratamiento)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, orden.getCodigo());
            stmt.setString(3, orden.getDescripcion());
            stmt.setInt(4, orden.getCantidadVisitas());
            stmt.setString(5, orden.getEstado());
            stmt.setString(6, orden.getContratante().getCodigo());

            if (orden instanceof LimpiezaVidrios vidrios) {
                stmt.setString(2, "VIDRIOS");
                stmt.setInt(7, vidrios.getMetrosCuadrados());
                stmt.setString(8, vidrios.getAcceso());
                stmt.setNull(9, Types.VARCHAR);
                stmt.setNull(10, Types.VARCHAR);
            } else if (orden instanceof LimpiezaTapices tapices) {
                stmt.setString(2, "TAPICES");
                stmt.setNull(7, Types.INTEGER);
                stmt.setNull(8, Types.VARCHAR);
                stmt.setString(9, tapices.getMaterial());
                stmt.setString(10, tapices.getTratamiento());
            } else {
                throw new RutaLimpiaException("Tipo de orden de limpieza no soportado.");
            }

            int filasAfectadas = stmt.executeUpdate();
            if (filasAfectadas == 0) {
                throw new RutaLimpiaException("No se pudo guardar la orden " + orden.getCodigo() + ".");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new EntidadDuplicadaException(
                    "Ya existe una orden con el código '" + orden.getCodigo() + "' o el contratante no existe."
            );
        } catch (SQLException e) {
            throw new RutaLimpiaException("Error al guardar la orden de limpieza en la base de datos.", e);
        }
    }

    @Override
    public boolean actualizar(OrdenLimpieza orden) throws RutaLimpiaException {
        String sql = """
                UPDATE orden_limpieza
                SET tipo_orden = ?, descripcion = ?, cantidad_visitas = ?, estado = ?, contratante_codigo = ?,
                    metros_cuadrados = ?, acceso = ?, material = ?, tratamiento = ?
                WHERE codigo = ?
                """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(2, orden.getDescripcion());
            stmt.setInt(3, orden.getCantidadVisitas());
            stmt.setString(4, orden.getEstado());
            stmt.setString(5, orden.getContratante().getCodigo());

            if (orden instanceof LimpiezaVidrios vidrios) {
                stmt.setString(1, "VIDRIOS");
                stmt.setInt(6, vidrios.getMetrosCuadrados());
                stmt.setString(7, vidrios.getAcceso());
                stmt.setNull(8, Types.VARCHAR);
                stmt.setNull(9, Types.VARCHAR);
            } else if (orden instanceof LimpiezaTapices tapices) {
                stmt.setString(1, "TAPICES");
                stmt.setNull(6, Types.INTEGER);
                stmt.setNull(7, Types.VARCHAR);
                stmt.setString(8, tapices.getMaterial());
                stmt.setString(9, tapices.getTratamiento());
            } else {
                throw new RutaLimpiaException("Tipo de orden de limpieza no soportado.");
            }

            stmt.setString(10, orden.getCodigo());
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RutaLimpiaException("Error al actualizar la orden " + orden.getCodigo() + ".", e);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws RutaLimpiaException {
        String sql = "DELETE FROM orden_limpieza WHERE codigo = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigo.trim().toUpperCase());
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RutaLimpiaException("Error al eliminar la orden " + codigo + ".", e);
        }
    }

    @Override
    public Optional<OrdenLimpieza> buscarPorCodigo(String codigo) throws RutaLimpiaException {
        String sql = SELECT_BASE + " WHERE o.codigo = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigo.trim().toUpperCase());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearOrden(rs));
                }
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RutaLimpiaException("Error al buscar la orden con código " + codigo + ".", e);
        }
    }

    @Override
    public List<OrdenLimpieza> listarPorContratante(String codigoContratante) throws RutaLimpiaException {
        String sql = SELECT_BASE + " WHERE c.codigo = ? ORDER BY o.codigo ASC";
        List<OrdenLimpieza> lista = new ArrayList<>();

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigoContratante.trim().toUpperCase());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearOrden(rs));
                }
            }
            return lista;

        } catch (SQLException e) {
            throw new RutaLimpiaException("Error al listar las órdenes del contratante " + codigoContratante + ".", e);
        }
    }

    @Override
    public List<OrdenLimpieza> listarTodas() throws RutaLimpiaException {
        String sql = SELECT_BASE + " ORDER BY o.codigo ASC";
        List<OrdenLimpieza> lista = new ArrayList<>();

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearOrden(rs));
            }
            return lista;

        } catch (SQLException e) {
            throw new RutaLimpiaException("Error al listar las órdenes de limpieza.", e);
        }
    }

    private OrdenLimpieza mapearOrden(ResultSet rs) throws SQLException, RutaLimpiaException {
        Contratante contratante = new Contratante(
                rs.getString("c_codigo"),
                rs.getString("c_nombre"),
                rs.getString("c_correo")
        );

        String codigo = rs.getString("codigo");
        String tipoOrden = rs.getString("tipo_orden");
        String descripcion = rs.getString("descripcion");
        int cantidadVisitas = rs.getInt("cantidad_visitas");
        String estado = rs.getString("estado");

        OrdenLimpieza orden;
        if ("VIDRIOS".equalsIgnoreCase(tipoOrden)) {
            orden = new LimpiezaVidrios(
                    codigo,
                    descripcion,
                    cantidadVisitas,
                    contratante,
                    rs.getInt("metros_cuadrados"),
                    rs.getString("acceso")
            );
        } else if ("TAPICES".equalsIgnoreCase(tipoOrden)) {
            orden = new LimpiezaTapices(
                    codigo,
                    descripcion,
                    cantidadVisitas,
                    contratante,
                    rs.getString("material"),
                    rs.getString("tratamiento")
            );
        } else {
            throw new RutaLimpiaException("Tipo de orden desconocido en base de datos: " + tipoOrden);
        }

        orden.setEstado(estado);
        return orden;
    }
}