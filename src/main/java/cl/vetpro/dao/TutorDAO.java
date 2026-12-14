package cl.vetpro.dao;

import cl.vetpro.excepcion.PersistenciaException;
import cl.vetpro.modelo.Tutor;

import java.util.List;

public interface TutorDAO {
    void insertar(Tutor tutor) throws PersistenciaException;

    Tutor buscarPorRut(String rut) throws PersistenciaException;

    boolean existeRut(String rut) throws PersistenciaException;

    List<Tutor> listarTodos() throws PersistenciaException;
}
