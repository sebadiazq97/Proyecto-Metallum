package cl.duoc.metallum.repository;

import cl.duoc.metallum.dao.EmpresaDAO;
import cl.duoc.metallum.dao.MaquinariaDAO;
import cl.duoc.metallum.dao.PersistenciaException;
import cl.duoc.metallum.model.EmpresaMinera;
import cl.duoc.metallum.model.MaquinariaMinera;

import java.util.List;

/**
 * Capa de repositorio central para los controladores.
 * Coordina los DAO y centraliza las reglas de negocio de unicidad e integridad referencial.
 */
public class MetallumRepository {

    private final EmpresaDAO empresaDAO;
    private final MaquinariaDAO maquinariaDAO;

    public MetallumRepository(EmpresaDAO empresaDAO, MaquinariaDAO maquinariaDAO) {
        if (empresaDAO == null || maquinariaDAO == null) {
            throw new IllegalArgumentException("Los DAO no pueden ser nulos.");
        }
        this.empresaDAO = empresaDAO;
        this.maquinariaDAO = maquinariaDAO;
    }

    public boolean verificarConexion() {
        try {
            empresaDAO.obtenerTodos();
            return true;
        } catch (PersistenciaException e) {
            return false;
        }
    }

    // ===================================================
    // ==================== EMPRESAS =====================
    // ===================================================

    public List<EmpresaMinera> obtenerEmpresas() throws PersistenciaException {
        return empresaDAO.obtenerTodos();
    }

    public EmpresaMinera buscarEmpresaPorRut(String rut) throws PersistenciaException {
        if (rut == null || rut.isBlank()) {
            return null;
        }
        return empresaDAO.buscarPorRut(rut.trim().toUpperCase());
    }

    public void registrarEmpresa(EmpresaMinera empresa) throws PersistenciaException {
        if (empresa == null) {
            throw new IllegalArgumentException("La empresa es obligatoria.");
        }
        String rutNormalizado = empresa.getRut().trim().toUpperCase();
        EmpresaMinera existente = empresaDAO.buscarPorRut(rutNormalizado);
        if (existente != null) {
            throw new IllegalArgumentException("Ya existe una empresa registrada con el RUT " + rutNormalizado + ".");
        }
        empresaDAO.insertar(empresa);
    }

    public void actualizarEmpresa(EmpresaMinera empresa) throws PersistenciaException {
        if (empresa == null || empresa.getId() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una empresa válida para actualizar.");
        }
        String rutNormalizado = empresa.getRut().trim().toUpperCase();
        EmpresaMinera existenteConRut = empresaDAO.buscarPorRut(rutNormalizado);
        if (existenteConRut != null && existenteConRut.getId() != empresa.getId()) {
            throw new IllegalArgumentException("El RUT " + rutNormalizado + " ya pertenece a otra empresa.");
        }
        empresaDAO.actualizar(empresa);
    }

    public void eliminarEmpresa(int idEmpresa) throws PersistenciaException {
        if (idEmpresa <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una empresa válida para eliminar.");
        }
        int asociadas = maquinariaDAO.contarPorEmpresa(idEmpresa);
        if (asociadas > 0) {
            throw new IllegalArgumentException(
                    "No se puede eliminar la empresa porque tiene " + asociadas + " maquinaria(s) asociada(s)."
            );
        }
        empresaDAO.eliminar(idEmpresa);
    }

    // =====================================================
    // ==================== MAQUINARIAS ====================
    // =====================================================

    public List<MaquinariaMinera> obtenerMaquinarias() throws PersistenciaException {
        return maquinariaDAO.obtenerTodos();
    }

    public MaquinariaMinera buscarMaquinariaPorCodigo(String codigoInterno) throws PersistenciaException {
        if (codigoInterno == null || codigoInterno.isBlank()) {
            return null;
        }
        return maquinariaDAO.buscarPorCodigo(codigoInterno.trim().toUpperCase());
    }

    public void registrarMaquinaria(MaquinariaMinera maquinaria) throws PersistenciaException {
        if (maquinaria == null) {
            throw new IllegalArgumentException("La maquinaria es obligatoria.");
        }
        if (maquinaria.getEmpresa() == null || maquinaria.getEmpresa().getId() <= 0) {
            throw new IllegalArgumentException("Debe asociar una empresa minera registrada.");
        }
        String codigoNormalizado = maquinaria.getCodigoInterno().trim().toUpperCase();
        MaquinariaMinera existente = maquinariaDAO.buscarPorCodigo(codigoNormalizado);
        if (existente != null) {
            throw new IllegalArgumentException(
                    "Ya existe una maquinaria con el código interno " + codigoNormalizado + "."
            );
        }
        maquinaria.setEstado(MaquinariaMinera.ESTADO_OPERATIVO);
        maquinariaDAO.insertar(maquinaria);
    }

    public void actualizarMaquinaria(MaquinariaMinera maquinaria) throws PersistenciaException {
        if (maquinaria == null) {
            throw new IllegalArgumentException("La maquinaria es obligatoria.");
        }
        if (maquinaria.getEmpresa() == null || maquinaria.getEmpresa().getId() <= 0) {
            throw new IllegalArgumentException("Debe asociar una empresa minera registrada.");
        }
        String codigoNormalizado = maquinaria.getCodigoInterno().trim().toUpperCase();
        MaquinariaMinera existente = maquinariaDAO.buscarPorCodigo(codigoNormalizado);
        if (existente == null) {
            throw new IllegalArgumentException(
                    "No se encontró la maquinaria con código " + codigoNormalizado + "."
            );
        }
        maquinariaDAO.actualizar(maquinaria);
    }

    public void eliminarMaquinaria(String codigoInterno) throws PersistenciaException {
        if (codigoInterno == null || codigoInterno.isBlank()) {
            throw new IllegalArgumentException("Debe indicar un código interno válido.");
        }
        maquinariaDAO.eliminar(codigoInterno.trim().toUpperCase());
    }
}