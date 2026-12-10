package cl.duoc.metallum.dao;

import cl.duoc.metallum.model.MaquinariaMinera;
import java.util.List;

/**
 * Contrato de acceso a datos para la jerarquía MaquinariaMinera.
 */
public interface MaquinariaDAO {

    List<MaquinariaMinera> obtenerTodos() throws PersistenciaException;

    MaquinariaMinera buscarPorCodigo(String codigoInterno) throws PersistenciaException;

    void insertar(MaquinariaMinera maquinaria) throws PersistenciaException;

    void actualizar(MaquinariaMinera maquinaria) throws PersistenciaException;

    void eliminar(String codigoInterno) throws PersistenciaException;

    int contarPorEmpresa(int idEmpresa) throws PersistenciaException;
}