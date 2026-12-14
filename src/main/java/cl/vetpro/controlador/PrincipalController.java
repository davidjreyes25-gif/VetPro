package cl.vetpro.controlador;

import cl.vetpro.excepcion.PersistenciaException;
import cl.vetpro.modelo.Paciente;
import cl.vetpro.modelo.TipoPaciente;
import cl.vetpro.repository.PacienteRepository;
import cl.vetpro.repository.TutorRepository;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class PrincipalController {
    private static final String TODOS = "Todos";

    private final PacienteRepository pacienteRepo;
    private final TutorRepository tutorRepo;

    @FXML private TextField txtBusqueda;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<Paciente> tablaPacientes;
    @FXML private TableColumn<Paciente, String> colCodigo;
    @FXML private TableColumn<Paciente, String> colNombre;
    @FXML private TableColumn<Paciente, String> colTipo;
    @FXML private TableColumn<Paciente, String> colTutor;
    @FXML private TableColumn<Paciente, String> colEstado;
    @FXML private TableColumn<Paciente, String> colCosto;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Label lblMensaje;

    private FilteredList<Paciente> pacientesFiltrados;

    public PrincipalController(PacienteRepository pacienteRepo, TutorRepository tutorRepo) {
        this.pacienteRepo = pacienteRepo;
        this.tutorRepo = tutorRepo;
    }

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarFiltros();

        btnEditar.disableProperty().bind(
                tablaPacientes.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(
                tablaPacientes.getSelectionModel().selectedItemProperty().isNull());

        try {
            pacienteRepo.cargarTodos();
            tutorRepo.cargarTodos();
            lblMensaje.setText("Pacientes cargados: " + pacienteRepo.getPacientes().size());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
            lblMensaje.setText("No se pudo cargar la información.");
        }
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        colNombre.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombre()));
        colTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getTipo().getEtiqueta()));
        colTutor.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getTutor().getNombreCompleto()));
        colEstado.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getEstado().getEtiqueta()));

        colCosto.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                formatearPesos(c.getValue().calcularCostoConsulta())));
    }

    private void configurarFiltros() {
        cmbFiltroTipo.getItems().add(TODOS);
        for (TipoPaciente tipo : TipoPaciente.values()) {
            cmbFiltroTipo.getItems().add(tipo.getEtiqueta());
        }
        cmbFiltroTipo.setValue(TODOS);

        pacientesFiltrados = new FilteredList<>(pacienteRepo.getPacientes(), p -> true);
        SortedList<Paciente> ordenados = new SortedList<>(pacientesFiltrados);
        ordenados.comparatorProperty().bind(tablaPacientes.comparatorProperty());
        tablaPacientes.setItems(ordenados);

        txtBusqueda.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
    }

    private void aplicarFiltro() {
        TipoPaciente tipo = null;
        String seleccion = cmbFiltroTipo.getValue();
        if (seleccion != null && !TODOS.equals(seleccion)) {
            tipo = TipoPaciente.desdeEtiqueta(seleccion);
        }
        pacientesFiltrados.setPredicate(pacienteRepo.criterioBusqueda(txtBusqueda.getText(), tipo));
        lblMensaje.setText("Mostrando " + pacientesFiltrados.size() + " de "
                + pacienteRepo.getPacientes().size() + " pacientes.");
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Paciente seleccionado = tablaPacientes.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
        }
    }

    @FXML
    private void onEliminar() {
        Paciente seleccionado = tablaPacientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        boolean acepta = Alertas.confirmar("Eliminar paciente", "¿Desea eliminar la ficha de "
                + seleccionado.getNombre() + " (" + seleccionado.getCodigo() + ") de "
                + seleccionado.getTutor().getNombreCompleto()
                + "? Esta acción no se puede deshacer.");
        if (!acepta) {
            return;
        }
        try {
            pacienteRepo.eliminar(seleccionado);
            lblMensaje.setText("Paciente " + seleccionado.getCodigo() + " eliminado.");
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getMessage());
        }
    }

    private void abrirFormulario(Paciente pacienteAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/formulario.fxml"));
            loader.setControllerFactory(
                    tipo -> new FormularioController(pacienteRepo, tutorRepo, pacienteAEditar));
            Parent raiz = loader.load();
            FormularioController formulario = loader.getController();

            Stage ventana = new Stage();
            ventana.initOwner(tablaPacientes.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setTitle(pacienteAEditar == null ? "Registrar paciente" : "Editar paciente");
            ventana.setScene(new Scene(raiz));
            ventana.setResizable(false);
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                tablaPacientes.refresh();
                aplicarFiltro();
                lblMensaje.setText(pacienteAEditar == null ? "Paciente registrado correctamente."
                        : "Paciente actualizado correctamente.");
            }
        } catch (IOException e) {
            Alertas.error("Error de interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private String formatearPesos(int monto) {
        return "$" + String.format("%,d", monto).replace(',', '.');
    }
}
