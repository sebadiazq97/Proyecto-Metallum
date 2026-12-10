package cl.duoc.metallum.dao;

import cl.duoc.metallum.conexion.ConexionBD;
import cl.duoc.metallum.model.CamionExtraccion;
import cl.duoc.metallum.model.EmpresaMinera;
import cl.duoc.metallum.model.ExcavadoraHidraulica;
import cl.duoc.metallum.model.MaquinariaMinera;
import cl.duoc.metallum.model.Perforadora;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de MaquinariaDAO con reconstrucción polimórfica y sentencias parametrizadas.
 */
public class MaquinariaJdbcDAO implements MaquinariaDAO {

    private static final String SELECT_BASE =
            "SELECT m.id, m.codigo_interno, m.tipo, m.marca, m.modelo, m.anio_fabricacion, " +
                    "m.horas_operacion, m.estado, m.capacidad_toneladas, m.tipo_traccion, " +
                    "m.capacidad_balde_m3, m.tren_rodaje, m.diametro_pulgadas, m.sistema_perforacion, " +
                    "e.id AS emp_id, e.rut AS emp_rut, e.razon_social AS emp_razon_social, " +
                    "e.faena AS emp_faena, e.telefono AS emp_telefono " +
                    "FROM maquinarias_mineras m " +
                    "INNER JOIN empresas_mineras e ON m.id_empresa = e.id ";

    @Override
    public List<MaquinariaMinera> obtenerTodos() throws PersistenciaException {
        List<MaquinariaMinera> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY m.codigo_interno ASC";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearMaquinaria(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener maquinarias desde MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public MaquinariaMinera buscarPorCodigo(String codigoInterno) throws PersistenciaException {
        String sql = SELECT_BASE + "WHERE m.codigo_interno = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoInterno);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearMaquinaria(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar maquinaria por código: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(MaquinariaMinera maquinaria) throws PersistenciaException {
        String sql =
                "INSERT INTO maquinarias_mineras (" +
                        "codigo_interno, tipo, marca, modelo, anio_fabricacion, horas_operacion, estado, id_empresa, " +
                        "capacidad_toneladas, tipo_traccion, capacidad_balde_m3, tren_rodaje, diametro_pulgadas, sistema_perforacion" +
                        ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, maquinaria.getCodigoInterno());
            ps.setString(2, maquinaria.getTipo());
            ps.setString(3, maquinaria.getMarca());
            ps.setString(4, maquinaria.getModelo());
            ps.setInt(5, maquinaria.getAnioFabricacion());
            ps.setDouble(6, maquinaria.getHorasOperacion());
            ps.setString(7, maquinaria.getEstado());
            ps.setInt(8, maquinaria.getEmpresa().getId());

            asignarParametrosEspecificos(ps, maquinaria, 9);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    maquinaria.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la maquinaria en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(MaquinariaMinera maquinaria) throws PersistenciaException {
        String sql =
                "UPDATE maquinarias_mineras SET " +
                        "marca = ?, modelo = ?, anio_fabricacion = ?, horas_operacion = ?, estado = ?, id_empresa = ?, " +
                        "capacidad_toneladas = ?, tipo_traccion = ?, capacidad_balde_m3 = ?, tren_rodaje = ?, " +
                        "diametro_pulgadas = ?, sistema_perforacion = ? " +
                        "WHERE codigo_interno = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maquinaria.getMarca());
            ps.setString(2, maquinaria.getModelo());
            ps.setInt(3, maquinaria.getAnioFabricacion());
            ps.setDouble(4, maquinaria.getHorasOperacion());
            ps.setString(5, maquinaria.getEstado());
            ps.setInt(6, maquinaria.getEmpresa().getId());

            asignarParametrosEspecificos(ps, maquinaria, 7);
            ps.setString(13, maquinaria.getCodigoInterno());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la maquinaria en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigoInterno) throws PersistenciaException {
        String sql = "DELETE FROM maquinarias_mineras WHERE codigo_interno = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoInterno);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la maquinaria en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarPorEmpresa(int idEmpresa) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM maquinarias_mineras WHERE id_empresa = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idEmpresa);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar maquinarias por empresa: " + e.getMessage(), e);
        }
    }

    private void asignarParametrosEspecificos(PreparedStatement ps, MaquinariaMinera maquinaria, int indiceInicio)
            throws SQLException {
        ps.setNull(indiceInicio, Types.DOUBLE);
        ps.setNull(indiceInicio + 1, Types.VARCHAR);
        ps.setNull(indiceInicio + 2, Types.DOUBLE);
        ps.setNull(indiceInicio + 3, Types.VARCHAR);
        ps.setNull(indiceInicio + 4, Types.INTEGER);
        ps.setNull(indiceInicio + 5, Types.VARCHAR);

        if (maquinaria instanceof CamionExtraccion camion) {
            ps.setDouble(indiceInicio, camion.getCapacidadToneladas());
            ps.setString(indiceInicio + 1, camion.getTipoTraccion());
        } else if (maquinaria instanceof ExcavadoraHidraulica excavadora) {
            ps.setDouble(indiceInicio + 2, excavadora.getCapacidadBaldeM3());
            ps.setString(indiceInicio + 3, excavadora.getTrenRodaje());
        } else if (maquinaria instanceof Perforadora perforadora) {
            ps.setInt(indiceInicio + 4, perforadora.getDiametroPulgadas());
            ps.setString(indiceInicio + 5, perforadora.getSistemaPerforacion());
        }
    }

    private MaquinariaMinera mapearMaquinaria(ResultSet rs) throws SQLException, PersistenciaException {
        EmpresaMinera empresa = new EmpresaMinera(
                rs.getInt("emp_id"),
                rs.getString("emp_rut"),
                rs.getString("emp_razon_social"),
                rs.getString("emp_faena"),
                rs.getString("emp_telefono")
        );

        int id = rs.getInt("id");
        String codigo = rs.getString("codigo_interno");
        String tipo = rs.getString("tipo");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio_fabricacion");
        double horas = rs.getDouble("horas_operacion");
        String estado = rs.getString("estado");

        if (CamionExtraccion.TIPO.equals(tipo)) {
            return new CamionExtraccion(
                    id, codigo, marca, modelo, anio, horas, estado, empresa,
                    rs.getDouble("capacidad_toneladas"),
                    rs.getString("tipo_traccion")
            );
        } else if (ExcavadoraHidraulica.TIPO.equals(tipo)) {
            return new ExcavadoraHidraulica(
                    id, codigo, marca, modelo, anio, horas, estado, empresa,
                    rs.getDouble("capacidad_balde_m3"),
                    rs.getString("tren_rodaje")
            );
        } else if (Perforadora.TIPO.equals(tipo)) {
            return new Perforadora(
                    id, codigo, marca, modelo, anio, horas, estado, empresa,
                    rs.getInt("diametro_pulgadas"),
                    rs.getString("sistema_perforacion")
            );
        } else {
            throw new PersistenciaException("Tipo de maquinaria desconocido en base de datos: " + tipo);
        }
    }
}