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
 * Classe principale per l'avvio dell'applicazione JavaFX "DisegnoGeometrico".
 * Carica l'interfaccia utente definita nel file FXML e imposta lo stage principale.
 */
public class DisegnoGeometrico extends Application {

    /**
     * Punto di ingresso dell'applicazione JavaFX.
     * Carica il file FXML, imposta l'icona, il titolo e mostra la finestra principale.
     *
     * @param stage Lo stage principale fornito dal sistema JavaFX.
     * @throws Exception Se il file FXML non viene trovato o se si verificano errori nel caricamento della UI.
     */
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

    /**
     * Metodo main, punto di ingresso dell'applicazione.
     * Chiama {@code launch(args)} per avviare il ciclo di vita JavaFX.
     *
     * @param args Argomenti da linea di comando (non utilizzati).
     */
    public static void main(String[] args) {
        launch(args);
    }
}
