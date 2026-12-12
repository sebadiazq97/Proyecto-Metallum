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
 * Implementación JDBC de MaquinariaDAO con INNER JOIN a empresas_mineras,
 * reconstrucción polimórfica, manejo seguro de nulos y sentencias parametrizadas.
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
        if (codigoInterno == null || codigoInterno.isBlank()) {
            return null;
        }
        String sql = SELECT_BASE + "WHERE m.codigo_interno = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoInterno.trim().toUpperCase());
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
        validarMaquinariaParaPersistencia(maquinaria, false);

        String sql =
                "INSERT INTO maquinarias_mineras (" +
                        "codigo_interno, tipo, marca, modelo, anio_fabricacion, horas_operacion, estado, id_empresa, " +
                        "capacidad_toneladas, tipo_traccion, capacidad_balde_m3, tren_rodaje, diametro_pulgadas, sistema_perforacion" +
                        ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, maquinaria.getCodigoInterno().trim().toUpperCase());
            ps.setString(2, maquinaria.getTipo().trim());
            ps.setString(3, maquinaria.getMarca().trim());
            ps.setString(4, maquinaria.getModelo().trim());
            ps.setInt(5, maquinaria.getAnioFabricacion());
            ps.setDouble(6, maquinaria.getHorasOperacion());
            ps.setString(7, maquinaria.getEstado().trim());
            ps.setInt(8, maquinaria.getEmpresa().getId());

            asignarParametrosEspecificos(ps, maquinaria, 9);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo insertar la maquinaria en MySQL.");
            }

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
        validarMaquinariaParaPersistencia(maquinaria, true);

        String sql =
                "UPDATE maquinarias_mineras SET " +
                        "tipo = ?, marca = ?, modelo = ?, anio_fabricacion = ?, horas_operacion = ?, estado = ?, id_empresa = ?, " +
                        "capacidad_toneladas = ?, tipo_traccion = ?, capacidad_balde_m3 = ?, tren_rodaje = ?, " +
                        "diametro_pulgadas = ?, sistema_perforacion = ? " +
                        "WHERE codigo_interno = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maquinaria.getTipo().trim());
            ps.setString(2, maquinaria.getMarca().trim());
            ps.setString(3, maquinaria.getModelo().trim());
            ps.setInt(4, maquinaria.getAnioFabricacion());
            ps.setDouble(5, maquinaria.getHorasOperacion());
            ps.setString(6, maquinaria.getEstado().trim());
            ps.setInt(7, maquinaria.getEmpresa().getId());

            asignarParametrosEspecificos(ps, maquinaria, 8);
            ps.setString(14, maquinaria.getCodigoInterno().trim().toUpperCase());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException(
                        "No se encontró la maquinaria con código " + maquinaria.getCodigoInterno() + " para actualizar."
                );
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la maquinaria en MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigoInterno) throws PersistenciaException {
        if (codigoInterno == null || codigoInterno.isBlank()) {
            throw new PersistenciaException("Debe indicar un código interno válido para eliminar.");
        }
        String sql = "DELETE FROM maquinarias_mineras WHERE codigo_interno = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoInterno.trim().toUpperCase());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException(
                        "No se encontró la maquinaria con código " + codigoInterno + " para eliminar."
                );
            }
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

    private void validarMaquinariaParaPersistencia(MaquinariaMinera maquinaria, boolean esActualizacion)
            throws PersistenciaException {
        if (maquinaria == null) {
            throw new PersistenciaException("La maquinaria no puede ser nula.");
        }
        if (maquinaria.getCodigoInterno() == null || maquinaria.getCodigoInterno().isBlank()) {
            throw new PersistenciaException("El código interno de la maquinaria es obligatorio.");
        }
        if (maquinaria.getEmpresa() == null || maquinaria.getEmpresa().getId() <= 0) {
            throw new PersistenciaException("Debe asociar una empresa minera válida con ID mayor a 0.");
        }
        if (esActualizacion && maquinaria.getId() < 0) {
            throw new PersistenciaException("El ID de la maquinaria no puede ser negativo.");
        }
    }

    private void asignarParametrosEspecificos(PreparedStatement ps, MaquinariaMinera maquinaria, int indiceInicio)
            throws SQLException {
        ps.setNull(indiceInicio, Types.DECIMAL);
        ps.setNull(indiceInicio + 1, Types.VARCHAR);
        ps.setNull(indiceInicio + 2, Types.DECIMAL);
        ps.setNull(indiceInicio + 3, Types.VARCHAR);
        ps.setNull(indiceInicio + 4, Types.INTEGER);
        ps.setNull(indiceInicio + 5, Types.VARCHAR);

        if (maquinaria instanceof CamionExtraccion camion) {
            ps.setDouble(indiceInicio, camion.getCapacidadToneladas());
            if (camion.getTipoTraccion() != null && !camion.getTipoTraccion().isBlank()) {
                ps.setString(indiceInicio + 1, camion.getTipoTraccion().trim());
            } else {
                ps.setNull(indiceInicio + 1, Types.VARCHAR);
            }
        } else if (maquinaria instanceof ExcavadoraHidraulica excavadora) {
            ps.setDouble(indiceInicio + 2, excavadora.getCapacidadBaldeM3());
            if (excavadora.getTrenRodaje() != null && !excavadora.getTrenRodaje().isBlank()) {
                ps.setString(indiceInicio + 3, excavadora.getTrenRodaje().trim());
            } else {
                ps.setNull(indiceInicio + 3, Types.VARCHAR);
            }
        } else if (maquinaria instanceof Perforadora perforadora) {
            ps.setInt(indiceInicio + 4, perforadora.getDiametroPulgadas());
            if (perforadora.getSistemaPerforacion() != null && !perforadora.getSistemaPerforacion().isBlank()) {
                ps.setString(indiceInicio + 5, perforadora.getSistemaPerforacion().trim());
            } else {
                ps.setNull(indiceInicio + 5, Types.VARCHAR);
            }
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

        String tipoLimpio = tipo == null ? "" : tipo.trim();

        if (CamionExtraccion.TIPO.equalsIgnoreCase(tipoLimpio)) {
            double capacidadTon = obtenerDoubleNullable(rs, "capacidad_toneladas");
            String traccion = rs.getString("tipo_traccion");
            return new CamionExtraccion(
                    id, codigo, marca, modelo, anio, horas, estado, empresa,
                    capacidadTon,
                    traccion
            );
        } else if (ExcavadoraHidraulica.TIPO.equalsIgnoreCase(tipoLimpio)) {
            double capacidadBalde = obtenerDoubleNullable(rs, "capacidad_balde_m3");
            String tren = rs.getString("tren_rodaje");
            return new ExcavadoraHidraulica(
                    id, codigo, marca, modelo, anio, horas, estado, empresa,
                    capacidadBalde,
                    tren
            );
        } else if (Perforadora.TIPO.equalsIgnoreCase(tipoLimpio)) {
            int diametro = obtenerIntNullable(rs, "diametro_pulgadas");
            String sistema = rs.getString("sistema_perforacion");
            return new Perforadora(
                    id, codigo, marca, modelo, anio, horas, estado, empresa,
                    diametro,
                    sistema
            );
        } else {
            throw new PersistenciaException("Tipo de maquinaria desconocido en base de datos: " + tipo);
        }
    }

    private double obtenerDoubleNullable(ResultSet rs, String columna) throws SQLException {
        double valor = rs.getDouble(columna);
        return rs.wasNull() ? 0.0 : valor;
    }

    private int obtenerIntNullable(ResultSet rs, String columna) throws SQLException {
        int valor = rs.getInt(columna);
        return rs.wasNull() ? 0 : valor;
    }
}