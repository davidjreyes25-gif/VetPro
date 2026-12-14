package cl.vetpro.repository;

import cl.vetpro.dao.TutorDAO;
import cl.vetpro.excepcion.PersistenciaException;
import cl.vetpro.excepcion.ValidacionException;
import cl.vetpro.modelo.Tutor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class TutorRepository {
    private final TutorDAO dao;
    private final ObservableList<Tutor> tutores = FXCollections.observableArrayList();

    public TutorRepository(TutorDAO dao) {
        this.dao = dao;
    }

    public ObservableList<Tutor> getTutores() {
        return tutores;
    }

    public void cargarTodos() throws PersistenciaException {
        tutores.setAll(dao.listarTodos());
    }

    public void registrar(Tutor tutor) throws ValidacionException, PersistenciaException {
        if (dao.existeRut(tutor.getRut())) {
            throw new ValidacionException("Ya existe un tutor registrado con el RUT "
                    + tutor.getRut() + ".");
        }
        dao.insertar(tutor);
        cargarTodos();
    }
}
