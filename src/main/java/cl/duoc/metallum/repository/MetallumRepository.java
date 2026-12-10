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
