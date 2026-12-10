package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.example.controller.MainController;
import org.example.dao.ClienteDaoBD;
import org.example.dao.TrabajoDigitalizacionDaoBD;
import org.example.database.DatabaseConnection;
import org.example.repository.CintaVivaRepository;

import java.io.IOException;
import java.net.URL;

public class AppFX extends Application {

    private static final String VISTA_PRINCIPAL = "/view/main-view.fxml";
    private static final String ESTILOS = "/view/styles.css";

    @Override
    public void start(Stage stage) throws IOException {
        if (!DatabaseConnection.probarConexion()) {
            mostrarError("No hay conexion a mysql",
                    "No se pudo conectar con la base de datos.\n\n"
                            + "Verifica que mysql esté iniciado y que las credenciales "
                            + " sean correctas.");
            Platform.exit();
            return;
        }

        CintaVivaRepository repositorio = new CintaVivaRepository(
                new ClienteDaoBD(),
                new TrabajoDigitalizacionDaoBD()
        );

        FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_PRINCIPAL));
        Parent raiz = loader.load();

        MainController controlador = loader.getController();
        controlador.inicializarDatos(repositorio);

        Scene escena = new Scene(raiz);
        URL urlEstilos = getClass().getResource(ESTILOS);
        if (urlEstilos != null) {
            escena.getStylesheets().add(urlEstilos.toExternalForm());
        }

        stage.setTitle("CintaViva · Gestión de Digitalización");
        stage.setScene(escena);
        stage.setMinWidth(980);
        stage.setMinHeight(620);
        stage.show();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}