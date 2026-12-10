package cl.duoc.metallum.dao;

import cl.duoc.metallum.model.EmpresaMinera;
import java.util.List;

/**
 * Contrato de acceso a datos para la entidad EmpresaMinera.
 */
public interface EmpresaDAO {

    List<EmpresaMinera> obtenerTodos() throws PersistenciaException;

    EmpresaMinera buscarPorId(int id) throws PersistenciaException;

    EmpresaMinera buscarPorRut(String rut) throws PersistenciaException;

    void insertar(EmpresaMinera empresa) throws PersistenciaException;

    void actualizar(EmpresaMinera empresa) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}