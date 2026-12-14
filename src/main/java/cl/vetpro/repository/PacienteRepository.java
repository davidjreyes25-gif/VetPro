package cl.vetpro.repository;

import cl.vetpro.dao.PacienteDAO;
import cl.vetpro.excepcion.CapacidadExcedidaException;
import cl.vetpro.excepcion.PersistenciaException;
import cl.vetpro.excepcion.ValidacionException;
import cl.vetpro.modelo.Estado;
import cl.vetpro.modelo.Paciente;
import cl.vetpro.modelo.TipoPaciente;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class PacienteRepository {
    private final PacienteDAO dao;
    private final ObservableList<Paciente> pacientes = FXCollections.observableArrayList();

    public PacienteRepository(PacienteDAO dao) {
        this.dao = dao;
    }

    public ObservableList<Paciente> getPacientes() {
        return pacientes;
    }

    public void cargarTodos() throws PersistenciaException {
        pacientes.setAll(dao.listarTodos());
    }

    public void validarNuevo(Paciente paciente) throws ValidacionException, PersistenciaException {
        if (dao.existeCodigo(paciente.getCodigo())) {
            throw new ValidacionException("El código de ficha " + paciente.getCodigo()
                    + " ya está registrado. Ingrese un código distinto.");
        }
        if (paciente.getEstado() != Estado.DADO_DE_ALTA) {
            validarCapacidad(paciente.getTipo(), dao.contarSinAltaPorTipo(paciente.getTipo()));
        }
    }

    public void registrar(Paciente paciente) throws ValidacionException, PersistenciaException {
        validarNuevo(paciente);
        dao.insertar(paciente);
        cargarTodos();
    }

    public void actualizar(Paciente paciente) throws ValidacionException, PersistenciaException {
        Paciente anterior = dao.buscarPorCodigo(paciente.getCodigo());
        if (anterior == null) {
            throw new ValidacionException("El paciente " + paciente.getCodigo()
                    + " ya no existe en el sistema.");
        }
        if (paciente.getEstado() != Estado.DADO_DE_ALTA) {
            int actuales = dao.contarSinAltaPorTipo(paciente.getTipo());
            if (anterior.getEstado() != Estado.DADO_DE_ALTA) {
                actuales--;
            }
            validarCapacidad(paciente.getTipo(), actuales);
        }
        if (!dao.actualizar(paciente)) {
            throw new PersistenciaException("No se pudo actualizar el paciente "
                    + paciente.getCodigo() + ".");
        }
        cargarTodos();
    }

    public void eliminar(Paciente paciente) throws PersistenciaException {
        if (!dao.eliminar(paciente.getCodigo())) {
            throw new PersistenciaException("No se pudo eliminar el paciente "
                    + paciente.getCodigo() + ".");
        }
        pacientes.removeIf(p -> p.getCodigo().equals(paciente.getCodigo()));
    }

    public Predicate<Paciente> criterioBusqueda(String texto, TipoPaciente tipo) {
        String buscado = texto == null ? "" : texto.trim().toLowerCase();
        return p -> (tipo == null || p.getTipo() == tipo)
                && (buscado.isEmpty()
                || p.getCodigo().toLowerCase().contains(buscado)
                || p.getNombre().toLowerCase().contains(buscado)
                || p.getTutor().getRut().toLowerCase().contains(buscado)
                || p.getTutor().getNombreCompleto().toLowerCase().contains(buscado)
                || p.getTutor().getTelefono().contains(buscado));
    }

    public List<Paciente> buscar(String texto) {
        return buscar(texto, null);
    }

    public List<Paciente> buscar(String texto, TipoPaciente tipo) {
        return pacientes.stream().filter(criterioBusqueda(texto, tipo))
                .collect(Collectors.toList());
    }

    private void validarCapacidad(TipoPaciente tipo, int actuales) throws CapacidadExcedidaException {
        if (actuales >= tipo.getCapacidadMaxima()) {
            throw new CapacidadExcedidaException("La clínica ya tiene el máximo de "
                    + tipo.getCapacidadMaxima() + " pacientes de tipo " + tipo.getEtiqueta()
                    + " sin dar de alta. Dé de alta a uno antes de registrar otro.");
        }
    }
}
