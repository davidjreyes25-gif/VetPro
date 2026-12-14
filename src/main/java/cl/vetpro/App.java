package cl.vetpro;

import cl.vetpro.controlador.PrincipalController;
import cl.vetpro.dao.PacienteDAOImpl;
import cl.vetpro.dao.TutorDAOImpl;
import cl.vetpro.repository.PacienteRepository;
import cl.vetpro.repository.TutorRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage escenario) throws IOException {
        PacienteRepository pacienteRepo = new PacienteRepository(new PacienteDAOImpl());
        TutorRepository tutorRepo = new TutorRepository(new TutorDAOImpl());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("/vistas/principal.fxml"));
        loader.setControllerFactory(tipo -> new PrincipalController(pacienteRepo, tutorRepo));
        Parent raiz = loader.load();

        escenario.setTitle("VetPro - Gestión de pacientes");
        escenario.setScene(new Scene(raiz, 1000, 620));
        escenario.setMinWidth(880);
        escenario.setMinHeight(520);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
