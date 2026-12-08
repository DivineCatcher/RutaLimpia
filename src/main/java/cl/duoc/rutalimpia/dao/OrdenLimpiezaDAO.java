package cl.duoc.rutalimpia.dao;

import cl.duoc.rutalimpia.exception.EntidadDuplicadaException;
import cl.duoc.rutalimpia.exception.RutaLimpiaException;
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

public class OrdenLimpiezaDAO {

    public void guardar(OrdenLimpieza orden) throws RutaLimpiaException {
        String sql = """
                INSERT INTO orden_limpieza
                (codigo, tipo_orden, descripcion, cantidad_visitas, estado,
                 metros_cuadrados, acceso, material, tratamiento)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, orden.getCodigo());
            stmt.setString(3, orden.getDescripcion());
            stmt.setInt(4, orden.getCantidadVisitas());
            stmt.setString(5, orden.getEstado());

            if (orden instanceof LimpiezaVidrios vidrios) {
                stmt.setString(2, "VIDRIOS");
                stmt.setInt(6, vidrios.getMetrosCuadrados());
                stmt.setString(7, vidrios.getAcceso());
                stmt.setNull(8, Types.VARCHAR);
                stmt.setNull(9, Types.VARCHAR);
            } else if (orden instanceof LimpiezaTapices tapices) {
                stmt.setString(2, "TAPICES");
                stmt.setNull(6, Types.INTEGER);
                stmt.setNull(7, Types.VARCHAR);
                stmt.setString(8, tapices.getMaterial());
                stmt.setString(9, tapices.getTratamiento());
            } else {
                throw new RutaLimpiaException("Tipo de orden de limpieza no soportado.");
            }

            stmt.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new EntidadDuplicadaException(
                    "Ya existe una orden de limpieza registrada con el código '" + orden.getCodigo() + "'."
            );
        } catch (SQLException e) {
            throw new RutaLimpiaException("Error al guardar la orden de limpieza en la base de datos.", e);
        }
    }

    public Optional<OrdenLimpieza> buscarPorCodigo(String codigo) throws RutaLimpiaException {
        String sql = """
                SELECT codigo, tipo_orden, descripcion, cantidad_visitas, estado,
                       metros_cuadrados, acceso, material, tratamiento
                FROM orden_limpieza
                WHERE codigo = ?
                """;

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

    public List<OrdenLimpieza> listarTodas() throws RutaLimpiaException {
        String sql = """
                SELECT codigo, tipo_orden, descripcion, cantidad_visitas, estado,
                       metros_cuadrados, acceso, material, tratamiento
                FROM orden_limpieza
                ORDER BY codigo ASC
                """;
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

    public void actualizarEstado(String codigo, String nuevoEstado) throws RutaLimpiaException {
        String sql = "UPDATE orden_limpieza SET estado = ? WHERE codigo = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nuevoEstado);
            stmt.setString(2, codigo.trim().toUpperCase());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RutaLimpiaException("Error al actualizar el estado de la orden " + codigo + ".", e);
        }
    }

    private OrdenLimpieza mapearOrden(ResultSet rs) throws SQLException, RutaLimpiaException {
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
                    rs.getInt("metros_cuadrados"),
                    rs.getString("acceso")
            );
        } else if ("TAPICES".equalsIgnoreCase(tipoOrden)) {
            orden = new LimpiezaTapices(
                    codigo,
                    descripcion,
                    cantidadVisitas,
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
