package cl.duoc.metallum.repository;

import cl.duoc.metallum.dao.EmpresaDAO;
import cl.duoc.metallum.dao.MaquinariaDAO;
import cl.duoc.metallum.dao.PersistenciaException;
import cl.duoc.metallum.model.EmpresaMinera;
import cl.duoc.metallum.model.MaquinariaMinera;

import java.util.List;

/**
 * Se pondrá la Capa de Repository y cera única para los controladores.
 * Aquí la Centraliza reglas de negocio de unicidad e integridad referencial.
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
        return empresaDAO.buscarPorRut(rut);
    }

    public void registrarEmpresa(EmpresaMinera empresa) throws PersistenciaException {
        if (empresa == null) {
            throw new IllegalArgumentException("La empresa es obligatoria.");
        }
        EmpresaMinera existente = empresaDAO.buscarPorRut(empresa.getRut());
        if (existente != null) {
            throw new IllegalArgumentException("Ya existe una empresa registrada con el RUT " + empresa.getRut() + ".");
        }
        empresaDAO.insertar(empresa);
    }

    public void actualizarEmpresa(EmpresaMinera empresa) throws PersistenciaException {
        if (empresa == null || empresa.getId() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una empresa válida para actualizar.");
        }
        EmpresaMinera existenteConRut = empresaDAO.buscarPorRut(empresa.getRut());
        if (existenteConRut != null && existenteConRut.getId() != empresa.getId()) {
            throw new IllegalArgumentException("El RUT " + empresa.getRut() + " ya pertenece a otra empresa.");
        }
        empresaDAO.actualizar(empresa);
    }

    public void eliminarEmpresa(int idEmpresa) throws PersistenciaException {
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
        return maquinariaDAO.buscarPorCodigo(codigoInterno);
    }

    public void registrarMaquinaria(MaquinariaMinera maquinaria) throws PersistenciaException {
        if (maquinaria == null) {
            throw new IllegalArgumentException("La maquinaria es obligatoria.");
        }
        if (maquinaria.getEmpresa() == null || maquinaria.getEmpresa().getId() <= 0) {
            throw new IllegalArgumentException("Debe asociar una empresa minera registrada.");
        }
        MaquinariaMinera existente = maquinariaDAO.buscarPorCodigo(maquinaria.getCodigoInterno());
        if (existente != null) {
            throw new IllegalArgumentException(
                    "Ya existe una maquinaria con el código interno " + maquinaria.getCodigoInterno() + "."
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
        MaquinariaMinera existente = maquinariaDAO.buscarPorCodigo(maquinaria.getCodigoInterno());
        if (existente == null) {
            throw new IllegalArgumentException(
                    "No se encontró la maquinaria con código " + maquinaria.getCodigoInterno() + "."
            );
        }
        maquinariaDAO.actualizar(maquinaria);
    }

    public void eliminarMaquinaria(String codigoInterno) throws PersistenciaException {
        if (codigoInterno == null || codigoInterno.isBlank()) {
            throw new IllegalArgumentException("Debe indicar un código interno válido.");
        }
        maquinariaDAO.eliminar(codigoInterno);
    }
}