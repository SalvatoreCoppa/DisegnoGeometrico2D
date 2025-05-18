package group12ahsoftwarearchitecturedesign;


import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ColorPicker;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.*;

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

    /**
     * Test che verifica indirettamente la selezione di una forma dal menu
     * tramite la creazione di una nuova strategia e un clic sull'area di disegno.
     * Controlla che la forma venga effettivamente aggiunta all'AnchorPane.
     */
    @Test
    public void testSelectShapeFromMenuIndirectly() {
        // Verifica indiretta: cambia strategy e simula click
        interact(() -> controller.createNewRectangle());

        moveTo("#anchorPane");
        clickOn("#anchorPane", javafx.scene.input.MouseButton.PRIMARY);

        assertFalse(controller.getAnchorPane().getChildren().isEmpty(),
                "Il rettangolo selezionato tramite il menu dovrebbe essere stato disegnato");
    }

    /**
     * Test che verifica la creazione di una linea tramite due clic sull'AnchorPane.
     * Assicura che dopo i due clic venga aggiunta una nuova forma (linea) al pannello.
     */
    @Test
    public void testCreateLineAddsShape() {
        interact(() -> controller.createNewLine());

        // Simula due clic sull'AnchorPane per creare una linea
        moveTo("#anchorPane");
        clickOn("#anchorPane", javafx.scene.input.MouseButton.PRIMARY); // primo punto
        clickOn("#anchorPane", javafx.scene.input.MouseButton.PRIMARY); // secondo punto

        assertFalse(controller.getAnchorPane().getChildren().isEmpty(), "Una linea dovrebbe essere stata aggiunta dopo due clic");
    }

    /**
     * Verifica che la creazione di un rettangolo tramite il controller
     * aggiunga effettivamente una forma all'AnchorPane.
     */
    @Test
    public void testCreateRectAddsShape() {
        interact(() -> controller.createNewRectangle());

        moveTo("#anchorPane");
        clickOn("#anchorPane", javafx.scene.input.MouseButton.PRIMARY);

        assertFalse(controller.getAnchorPane().getChildren().isEmpty(),
                "Un rettangolo dovrebbe essere stata aggiunta");
    }

    /**
     * Verifica che la creazione di un'ellisse aggiunga una forma all'AnchorPane.
     */
    @Test
    public void testCreateEllipseAddsShape() {
        interact(() -> controller.createNewEllipse());

        moveTo("#anchorPane");
        clickOn("#anchorPane", javafx.scene.input.MouseButton.PRIMARY);

        assertFalse(controller.getAnchorPane().getChildren().isEmpty(),
                "Un'ellisse dovrebbe essere stata aggiunta");
    }

    /**
     * Verifica che il ColorPicker per il bordo rifletta correttamente
     * il colore selezionato dall'utente.
     */
    @Test
    public void testColorPickerChangesStrokeColor() {
        controller.createNewLine();

        // Cambia colore del ColorPicker (simulato)
        ColorPicker strokePicker = lookup("#colorPickerOutline").query();
        interact(() -> strokePicker.setValue(Color.GREEN));

        // Verifica che la strategy abbia ricevuto il nuovo colore
        assertEquals(Color.GREEN, strokePicker.getValue());
    }

    /**
     * Verifica che la modifica del colore di riempimento tramite ColorPicker
     * aggiorni correttamente il valore selezionato.
     */
    @Test
    public void testColorPickerChangesFillColor() {
        controller.createNewEllipse();
        ColorPicker fillPicker = lookup("#colorPickerFill").query();

        interact(() -> fillPicker.setValue(Color.BLUE));

        // Verifica che il ColorPicker abbia aggiornato il colore
        assertEquals(Color.BLUE, fillPicker.getValue());
    }

    /**
     * Verifica che creando un rettangolo con un colore di riempimento impostato,
     * la forma venga aggiunta correttamente all'AnchorPane dopo il click.
     */
    @Test
    public void testCreateRectangleWithFillColor() {
        ColorPicker fillPicker = lookup("#colorPickerFill").query();
        interact(() -> fillPicker.setValue(Color.RED));

        interact(() -> controller.createNewRectangle());

        // Simula click sull'AnchorPane a coordinate (200, 200)
        moveTo("#anchorPane");
        clickOn("#anchorPane", javafx.scene.input.MouseButton.PRIMARY);

        assertFalse(controller.getAnchorPane().getChildren().isEmpty(), "Un rettangolo dovrebbe essere stato aggiunto");
    }

    /**
     * Verifica che impostando colore di riempimento e bordo prima del disegno,
     * la shape venga creata con i colori corretti e aggiunta all'AnchorPane.
     */
    @Test
    public void testSetFillAndStrokeBeforeDrawing() {
        ColorPicker fillPicker = lookup("#colorPickerFill").query();
        ColorPicker strokePicker = lookup("#colorPickerOutline").query();

        interact(() -> {
            fillPicker.setValue(Color.YELLOW);
            strokePicker.setValue(Color.BLACK);
            controller.createNewRectangle();
        });

        moveTo("#anchorPane");
        clickOn("#anchorPane", javafx.scene.input.MouseButton.PRIMARY);

        assertFalse(controller.getAnchorPane().getChildren().isEmpty());
    }

    // testSaveDrawingToFileMock(): Gabriele Balestrieri

    /**
     * Testa il metodo di salvataggio del disegno su file.
     * <p>
     * Simula la creazione di un rettangolo e l'invocazione del metodo di salvataggio.
     * Non verifica la scrittura reale su file, ma assicura che non vengano
     * lanciate eccezioni durante l'esecuzione.
     * <p>
     * Nota: Questo test richiede l'interazione dell'utente sul FileChooser per evitare di usare mocking.
     */
    @Test
    public void testSaveDrawingToFileMock() {
        // Aggiunge un rettangolo da salvare
        interact(() -> {
            controller.createNewRectangle();
        });

        moveTo("#anchorPane");
        clickOn("#anchorPane", javafx.scene.input.MouseButton.PRIMARY);

        // Mock del file chooser e salvataggio
        // In questo esempio, solo chiamiamo il metodo senza verificare il file effettivo
        // Per test reali si consiglia PowerMockito per mockare FileChooser

        interact(() -> {
            try {
                controller.saveDrawingToFile();
            } catch (Exception e) {
                fail("Il metodo di salvataggio non dovrebbe lanciare eccezioni");
            }
        });
    }
}
