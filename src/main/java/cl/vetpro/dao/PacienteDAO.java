package cl.vetpro.dao;

import cl.vetpro.excepcion.PersistenciaException;
import cl.vetpro.modelo.Paciente;
import cl.vetpro.modelo.TipoPaciente;

import java.util.List;

public interface PacienteDAO {
    void insertar(Paciente paciente) throws PersistenciaException;

    boolean actualizar(Paciente paciente) throws PersistenciaException;

    boolean eliminar(String codigo) throws PersistenciaException;

    Paciente buscarPorCodigo(String codigo) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    List<Paciente> listarTodos() throws PersistenciaException;

    int contarSinAltaPorTipo(TipoPaciente tipo) throws PersistenciaException;
}
