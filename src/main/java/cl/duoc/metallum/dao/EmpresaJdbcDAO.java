package cl.duoc.metallum.dao;

import cl.duoc.metallum.conexion.ConexionBD;
import cl.duoc.metallum.model.EmpresaMinera;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de EmpresaDAO utilizando sentencias parametrizadas.
 */
public class EmpresaJdbcDAO implements EmpresaDAO {

    @Override
    public List<EmpresaMinera> obtenerTodos() throws PersistenciaException {
        List<EmpresaMinera> lista = new ArrayList<>();
        String sql = "SELECT id, rut, razon_social, faena, telefono FROM empresas_mineras ORDER BY razon_social ASC";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearEmpresa(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener las empresas desde MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public EmpresaMinera buscarPorId(int id) throws PersistenciaException {
        String sql = "SELECT id, rut, razon_social, faena, telefono FROM empresas_mineras WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearEmpresa(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la empresa por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public EmpresaMinera buscarPorRut(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            return null;
        }
        String sql = "SELECT id, rut, razon_social, faena, telefono FROM empresas_mineras WHERE rut = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearEmpresa(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la empresa por RUT: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(EmpresaMinera empresa) throws PersistenciaException {
        String sql = "INSERT INTO empresas_mineras (rut, razon_social, faena, telefono) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, empresa.getRut().trim().toUpperCase());
            ps.setString(2, empresa.getRazonSocial().trim());
            ps.setString(3, empresa.getFaena().trim());
            ps.setString(4, empresa.getTelefono().trim());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    empresa.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la empresa en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(EmpresaMinera empresa) throws PersistenciaException {
        String sql = "UPDATE empresas_mineras SET rut = ?, razon_social = ?, faena = ?, telefono = ? WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, empresa.getRut().trim().toUpperCase());
            ps.setString(2, empresa.getRazonSocial().trim());
            ps.setString(3, empresa.getFaena().trim());
            ps.setString(4, empresa.getTelefono().trim());
            ps.setInt(5, empresa.getId());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la empresa con ID " + empresa.getId() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la empresa en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM empresas_mineras WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la empresa con ID " + id + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la empresa en MySQL: " + e.getMessage(), e);
        }
    }

    private EmpresaMinera mapearEmpresa(ResultSet rs) throws SQLException {
        return new EmpresaMinera(
                rs.getInt("id"),
                rs.getString("rut"),
                rs.getString("razon_social"),
                rs.getString("faena"),
                rs.getString("telefono")
        );
    }
}