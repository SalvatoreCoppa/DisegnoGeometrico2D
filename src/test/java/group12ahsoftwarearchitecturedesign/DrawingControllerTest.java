package group12ahsoftwarearchitecturedesign;


import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import static org.junit.jupiter.api.Assertions.*;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

/**
 * Classe di test per {@link DrawingController}, utilizza TestFX per testare l'interfaccia grafica.
 * Verifica che l'area di disegno sia vuota all'avvio dell'applicazione.
 */
public class DrawingControllerTest extends ApplicationTest {

    private DrawingController controller;

    /**
     * Metodo chiamato da TestFX prima dell'esecuzione dei test.
     * Carica l'interfaccia grafica definita nel file FXML e inizializza il controller.
     *
     * @param stage Lo stage di test fornito da TestFX.
     * @throws Exception Se il file FXML non viene trovato o si verifica un errore durante il caricamento.
     */
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/FXMLDocument.fxml"));
        Parent root = loader.load();
        controller = loader.getController();

        stage.setScene(new Scene(root));
        stage.show();
    }

    /**
     * Test che verifica che l'area di disegno sia vuota all'avvio dell'applicazione.
     * L'AnchorPane non dovrebbe contenere alcuna forma finché l'utente non interagisce.
     */
    @Test
    public void testInitialDrawingAreaIsEmpty() {
        assertTrue(controller.getAnchorPane().getChildren().isEmpty(),
                "L'area di disegno dovrebbe essere vuota all'avvio");
    }

}
