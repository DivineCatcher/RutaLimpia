package cl.duoc.rutalimpia.dao;

import cl.duoc.rutalimpia.exception.EntidadDuplicadaException;
import cl.duoc.rutalimpia.exception.RutaLimpiaException;
import cl.duoc.rutalimpia.model.Contratante;
import cl.duoc.rutalimpia.util.ConexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContratanteDAO implements IContratanteDAO {

    public void guardar(Contratante contratante) throws RutaLimpiaException {
        String sql = "INSERT INTO contratante (codigo, nombre, correo) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, contratante.getCodigo());
            stmt.setString(2, contratante.getNombre());
            stmt.setString(3, contratante.getCorreo());
            int filasAfectadas = stmt.executeUpdate();
            if (filasAfectadas == 0) {
                throw new RutaLimpiaException("No se pudo guardar el contratante " + contratante.getCodigo() + ".");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new EntidadDuplicadaException(
                    "Ya existe un contratante registrado con el código '" + contratante.getCodigo() + "' o el mismo correo."
            );
        } catch (SQLException e) {
            throw new RutaLimpiaException("Error al guardar el contratante en la base de datos.", e);
        }
    }

    public Optional<Contratante> buscarPorCodigo(String codigo) throws RutaLimpiaException {
        String sql = "SELECT codigo, nombre, correo FROM contratante WHERE codigo = ?";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigo.trim().toUpperCase());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Contratante contratante = new Contratante(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    );
                    return Optional.of(contratante);
                }
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RutaLimpiaException("Error al buscar el contratante con código " + codigo + ".", e);
        }
    }

    public List<Contratante> listarTodos() throws RutaLimpiaException {
        String sql = "SELECT codigo, nombre, correo FROM contratante ORDER BY codigo ASC";
        List<Contratante> lista = new ArrayList<>();

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Contratante(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                ));
            }
            return lista;

        } catch (SQLException e) {
            throw new RutaLimpiaException("Error al listar los contratantes desde la base de datos.", e);
        }
    }
}