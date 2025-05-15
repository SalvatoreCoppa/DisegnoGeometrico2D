package group12ahsoftwarearchitecturedesign;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.InputStream;
import java.net.URL;

/**
 * Avvio dell'applicazione DisegnoGeometrico
 */
public class DisegnoGeometrico extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Caricamento dell'FXML
        URL fxmlUrl = getClass().getResource("/FXMLDocument.fxml");
        if (fxmlUrl == null) {
            throw new RuntimeException("FXMLDocument.fxml non trovato!");
        }
        Parent root = FXMLLoader.load(fxmlUrl);

        // Impostazione scena
        Scene scene = new Scene(root);

        // Icona dell'applicazione
        InputStream iconStream = getClass().getResourceAsStream("/img/paint-icon.png");
        if (iconStream != null) {
            stage.getIcons().add(new Image(iconStream));
        } else {
            System.err.println("Icona paint-icon.png non trovata!");
        }

        // Titolo e visualizzazione
        stage.setTitle("Group 12 - DisegnoGeometrico");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
