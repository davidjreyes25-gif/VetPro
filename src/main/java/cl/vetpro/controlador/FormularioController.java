package cl.vetpro.controlador;

import cl.vetpro.excepcion.PersistenciaException;
import cl.vetpro.excepcion.ValidacionException;
import cl.vetpro.modelo.Ave;
import cl.vetpro.modelo.Dieta;
import cl.vetpro.modelo.Estado;
import cl.vetpro.modelo.Gato;
import cl.vetpro.modelo.Paciente;
import cl.vetpro.modelo.Pelaje;
import cl.vetpro.modelo.Perro;
import cl.vetpro.modelo.Tamano;
import cl.vetpro.modelo.TipoPaciente;
import cl.vetpro.modelo.Tutor;
import cl.vetpro.repository.PacienteRepository;
import cl.vetpro.repository.TutorRepository;
import cl.vetpro.util.Validador;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class FormularioController {
    private final PacienteRepository pacienteRepo;
    private final TutorRepository tutorRepo;
    private final Paciente pacienteEditado;
    private boolean guardado = false;

    @FXML private Label lblTitulo;
    @FXML private ComboBox<TipoPaciente> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtRaza;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<Estado> cmbEstado;

    @FXML private ComboBox<Tutor> cmbTutor;
    @FXML private CheckBox chkNuevoTutor;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreTutor;
    @FXML private TextField txtTelefono;

    @FXML private Pane panePerro;
    @FXML private ComboBox<Tamano> cmbTamano;
    @FXML private TextField txtVacunas;
    @FXML private Pane paneGato;
    @FXML private ComboBox<Pelaje> cmbPelaje;
    @FXML private CheckBox chkEsterilizado;
    @FXML private Pane paneAve;
    @FXML private TextField txtEnvergadura;
    @FXML private ComboBox<Dieta> cmbDieta;

    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    public FormularioController(PacienteRepository pacienteRepo, TutorRepository tutorRepo,
                                Paciente pacienteEditado) {
        this.pacienteRepo = pacienteRepo;
        this.tutorRepo = tutorRepo;
        this.pacienteEditado = pacienteEditado;
    }

    public boolean isGuardado() {
        return guardado;
    }

    private boolean esEdicion() {
        return pacienteEditado != null;
    }

    @FXML
    private void initialize() {
        cmbTipo.getItems().setAll(TipoPaciente.values());
        cmbEstado.getItems().setAll(Estado.values());
        cmbTamano.getItems().setAll(Tamano.values());
        cmbPelaje.getItems().setAll(Pelaje.values());
        cmbDieta.getItems().setAll(Dieta.values());
        cmbTutor.setItems(tutorRepo.getTutores());

        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarTipo(nuevo));
        aplicarTipo(null);

        chkNuevoTutor.selectedProperty().addListener((obs, antes, ahora) -> {
            cmbTutor.setDisable(ahora);
            txtRut.setDisable(!ahora);
            txtNombreTutor.setDisable(!ahora);
            txtTelefono.setDisable(!ahora);
        });
        txtRut.setDisable(true);
        txtNombreTutor.setDisable(true);
        txtTelefono.setDisable(true);

        if (esEdicion()) {
            prepararEdicion();
        } else {
            lblTitulo.setText("Registrar paciente");
            cmbEstado.setValue(Estado.inicial());
            cmbEstado.setDisable(true);
            chkNuevoTutor.setSelected(tutorRepo.getTutores().isEmpty());
        }
    }

    private void aplicarTipo(TipoPaciente tipo) {
        panePerro.setDisable(tipo != TipoPaciente.PERRO);
        paneGato.setDisable(tipo != TipoPaciente.GATO);
        paneAve.setDisable(tipo != TipoPaciente.AVE);

        cmbTamano.setValue(null);
        txtVacunas.clear();
        cmbPelaje.setValue(null);
        chkEsterilizado.setSelected(false);
        txtEnvergadura.clear();
        cmbDieta.setValue(null);

        txtCodigo.setPromptText(tipo == null ? "Elija primero la especie" : tipo.getAyudaCodigo());
    }

    private void prepararEdicion() {
        Paciente p = pacienteEditado;
        lblTitulo.setText("Editar paciente " + p.getCodigo());

        cmbTipo.setValue(p.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(p.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(p.getNombre());
        txtRaza.setText(p.getRaza());
        txtAnio.setText(String.valueOf(p.getAnioNacimiento()));
        txtPeso.setText(String.valueOf(p.getPesoKg()));
        cmbEstado.setValue(p.getEstado());

        chkNuevoTutor.setDisable(true);
        for (Tutor t : tutorRepo.getTutores()) {
            if (t.getRut().equals(p.getTutor().getRut())) {
                cmbTutor.setValue(t);
            }
        }

        switch (p.getTipo()) {
            case PERRO -> {
                Perro x = (Perro) p;
                cmbTamano.setValue(x.getTamano());
                txtVacunas.setText(String.valueOf(x.getVacunas()));
            }
            case GATO -> {
                Gato x = (Gato) p;
                cmbPelaje.setValue(x.getPelaje());
                chkEsterilizado.setSelected(x.isEsterilizado());
            }
            case AVE -> {
                Ave x = (Ave) p;
                txtEnvergadura.setText(String.valueOf(x.getEnvergaduraCm()));
                cmbDieta.setValue(x.getDieta());
            }
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            Tutor tutor = obtenerTutor();
            Paciente paciente = construirPaciente(tutor);

            if (esEdicion()) {
                pacienteRepo.actualizar(paciente);
            } else {
                pacienteRepo.validarNuevo(paciente);
                if (chkNuevoTutor.isSelected()) {
                    tutorRepo.registrar(tutor);
                }
                pacienteRepo.registrar(paciente);
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException e) {
            lblError.setText(e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }

    private Tutor obtenerTutor() throws ValidacionException {
        if (chkNuevoTutor.isSelected()) {
            return new Tutor(txtRut.getText(), txtNombreTutor.getText(), txtTelefono.getText());
        }
        return Validador.opcionObligatoria(cmbTutor.getValue(), "Tutor");
    }

    private Paciente construirPaciente(Tutor tutor) throws ValidacionException {
        TipoPaciente tipo = Validador.opcionObligatoria(cmbTipo.getValue(), "Especie");
        String codigo = esEdicion() ? pacienteEditado.getCodigo() : txtCodigo.getText();
        String nombre = txtNombre.getText();
        String raza = txtRaza.getText();
        int anio = Validador.enteroEnRango(txtAnio.getText(), "El año de nacimiento",
                Validador.ANIO_MINIMO, Validador.anioActual());
        double peso = Validador.pesoKg(txtPeso.getText());
        Estado estado = Validador.opcionObligatoria(cmbEstado.getValue(), "Estado");

        return switch (tipo) {
            case PERRO -> new Perro(codigo, nombre, raza, anio, peso, estado, tutor,
                    Validador.opcionObligatoria(cmbTamano.getValue(), "Tamaño"),
                    Validador.enteroEnRango(txtVacunas.getText(), "La cantidad de vacunas", 0, 15));
            case GATO -> new Gato(codigo, nombre, raza, anio, peso, estado, tutor,
                    Validador.opcionObligatoria(cmbPelaje.getValue(), "Pelaje"),
                    chkEsterilizado.isSelected());
            case AVE -> new Ave(codigo, nombre, raza, anio, peso, estado, tutor,
                    Validador.decimalEnRango(txtEnvergadura.getText(), "La envergadura (cm)", 0, 300),
                    Validador.opcionObligatoria(cmbDieta.getValue(), "Dieta"));
        };
    }
}
