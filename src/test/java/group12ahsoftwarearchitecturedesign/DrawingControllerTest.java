package group12ahsoftwarearchitecturedesign;


import group12ahsoftwarearchitecturedesign.Command.SaveCommand;
import group12ahsoftwarearchitecturedesign.Shape.EllipseShape;
import group12ahsoftwarearchitecturedesign.Shape.RectShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Slider;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test class for verifying the functionality of the DrawingController component.
 * This class uses TestFX to simulate user interactions with the graphical interface
 * and JUnit5 for validating the expected outcomes of these interactions.
 * The tests are focused on ensuring correctness in drawing operations, command history management,
 * coloring operations, and file input/output functionality.
 * <p>
 * Fields:
 * - MIN_DIMENSION: Minimum dimension requirement for created shapes.
 * - MIN_LENGTH: Minimum length requirement for line creation.
 * - controller: The {@code DrawingController} instance to interact with.
 * <p>
 * The methods within this class validate diverse scenarios, such as initial state checks,
 * color assignment, undo operations, and file operations, to ensure the intended behavior of the application.
 * This class extends {@code org.testfx.framework.junit5.ApplicationTest}.
 */

@ExtendWith(ApplicationExtension.class)
public class DrawingControllerTest extends ApplicationTest {

    private static final double MIN_DIMENSION = 1.0;
    private static final double MIN_LENGTH = 1.0;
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
        boolean hasShapes = controller.getAnchorPane().getChildren().stream()
                .anyMatch(node -> node instanceof javafx.scene.shape.Shape);
        assertFalse(hasShapes, "L'area di disegno non dovrebbe contenere forme all'avvio");
    }

    /**
     * Verifica che tre figure di tipo diverso (rettangolo, ellisse e linea)
     * vengano correttamente create in sequenza. Ogni figura deve rispettare
     * i criteri minimi di dimensione e deve essere salvata nello storico dei comandi.
     * <p>
     * Il test simula:
     * <ul>
     *   <li>la creazione di un rettangolo tramite trascinamento;</li>
     *   <li>la creazione di un’ellisse con un altro trascinamento;</li>
     *   <li>la creazione di una linea con un terzo trascinamento.</li>
     * </ul>
     * Infine verifica che:
     * <ul>
     *   <li>ogni figura sia presente nell’area di disegno (non in anteprima);</li>
     *   <li>lo storico dei comandi contenga esattamente tre voci.</li>
     * </ul>
     */
    @Test
    public void testRectangleEllipseLineCreatedInSequence() {
        interact(() -> controller.createNewRectangle());
        moveTo("#anchorPane").press(MouseButton.PRIMARY);
        moveBy(-1.5, 40);
        release(MouseButton.PRIMARY);
        sleep(150);

        interact(() -> controller.createNewEllipse());
        moveTo("#anchorPane").moveBy(100, 50).press(MouseButton.PRIMARY);
        moveBy(4, 31);
        release(MouseButton.PRIMARY);
        sleep(150);

        interact(() -> controller.createNewLine());
        moveTo("#anchorPane").moveBy(80, 100).press(MouseButton.PRIMARY);
        moveBy(-3, -1);
        release(MouseButton.PRIMARY);
        sleep(300);

        interact(() -> controller.createNewRectangle());
        moveTo("#anchorPane").moveBy(-200, -200).press(MouseButton.PRIMARY);
        moveBy(-0.1, 15);
        release(MouseButton.PRIMARY);
        sleep(300);

        interact(() -> controller.createNewEllipse());
        moveTo("#anchorPane").moveBy(200, 200).press(MouseButton.PRIMARY);
        moveBy(-0.9, 1.9);
        release(MouseButton.PRIMARY);
        sleep(300);

        interact(() -> controller.createNewLine());
        moveTo("#anchorPane").moveBy(200, 150).press(MouseButton.PRIMARY);
        moveBy(-0.9, 0);
        release(MouseButton.PRIMARY);
        sleep(300);

        int rectangles = (int) lookup(node -> node instanceof Rectangle)
                .queryAll()
                .stream()
                .filter(r -> r.getStyleClass().isEmpty()).count();

        int ellipses = (int) lookup(node -> node instanceof Ellipse)
                .queryAll()
                .stream()
                .filter(e -> e.getStyleClass().isEmpty()).count();

        int lines = (int) lookup(node -> node instanceof Line)
                .queryAll()
                .stream()
                .filter(l -> l.getStyleClass().isEmpty()).count();

        assertEquals(1, rectangles, "Dovrebbe esserci un rettangolo.");
        assertEquals(1, ellipses, "Dovrebbe esserci un'ellisse.");
        assertEquals(1, lines, "Dovrebbe esserci una linea.");
        assertEquals(3, controller.getCommandHistory().size(), "Lo storico dei comandi deve contenere tre voci.");
    }

    /**
     * Verifica che la figura disegnata (in questo caso una linea) venga renderizzata
     * con il colore del bordo (stroke) selezionato dall’utente tramite il `ColorPicker`.
     * <p>
     * In questo test viene impostato il colore verde per il bordo prima della creazione
     * della strategia, e si controlla che la linea disegnata lo abbia effettivamente.
     */
    @Test
    public void testDrawnWithCorrectStrokeColor() {
        ColorPicker strokePicker = lookup("#colorPickerOutline").query();

        interact(() -> strokePicker.setValue(Color.GREEN));
        interact(() -> controller.createNewLine());

        moveTo("#anchorPane").press(MouseButton.PRIMARY);
        moveBy(10, 10);
        release(MouseButton.PRIMARY);
        sleep(300);

        Line line = lookup(node -> node instanceof Line)
                .queryAll()
                .stream()
                .filter(l -> l.getStyleClass().isEmpty())
                .map(l -> (Line) l)
                .findFirst()
                .orElse(null);

        assertNotNull(line, "La linea dovrebbe essere stata creata.");
        assertEquals(Color.GREEN, line.getStroke(), "Il colore del bordo deve essere verde.");
    }

    /**
     * Verifica che la figura disegnata (in questo caso un rettangolo) venga renderizzata
     * con il colore del bordo impostato, anche se il `ColorPicker` usato è quello del riempimento.
     * <p>
     * In questo test viene impostato il colore giallo e si verifica che il rettangolo
     * disegnato lo abbia come colore del bordo.
     */
    @Test
    public void testDrawnWithCorrectFillColor() {
        ColorPicker fillPicker = lookup("#colorPickerOutline").query();

        interact(() -> fillPicker.setValue(Color.YELLOW));
        interact(() -> controller.createNewRectangle());

        moveTo("#anchorPane").press(MouseButton.PRIMARY);
        moveBy(-9, 76);
        release(MouseButton.PRIMARY);
        sleep(300);

        Rectangle rectangle = lookup(node -> node instanceof Rectangle)
                .queryAll()
                .stream()
                .filter(r -> r.getStyleClass().isEmpty())
                .map(r -> (Rectangle) r)
                .findFirst()
                .orElse(null);

        assertNotNull(rectangle, "Il rettangolo dovrebbe essere stata creata.");
        assertEquals(Color.YELLOW, rectangle.getStroke(), "Il colore del bordo deve essere giallo.");
    }

    /**
     * Verifica che la figura disegnata (in questo caso un’ellisse) venga renderizzata
     * con entrambi i colori corretti: bordo (stroke) e riempimento (fill).
     * <p>
     * Il test imposta il bordo blu e il riempimento viola tramite i rispettivi `ColorPicker`,
     * poi disegna un'ellisse e verifica che entrambi i colori siano corretti.
     */
    @Test
    public void testDrawnWithCorrectStrokeAndFillColor() {
        ColorPicker strokePicker = lookup("#colorPickerOutline").query();
        ColorPicker fillPicker = lookup("#colorPickerFill").query();

        interact(() -> strokePicker.setValue(Color.BLUE));
        interact(() -> fillPicker.setValue(Color.PURPLE));
        interact(() -> controller.createNewEllipse());

        moveTo("#anchorPane").press(MouseButton.PRIMARY);
        moveBy(-9, 87.3);
        release(MouseButton.PRIMARY);
        sleep(300);

        Ellipse ellipse = lookup(node -> node instanceof Ellipse)
                .queryAll()
                .stream()
                .filter(e -> e.getStyleClass().isEmpty())
                .map(e -> (Ellipse) e)
                .findFirst()
                .orElse(null);

        assertNotNull(ellipse, "L'ellisse dovrebbe essere stata creata.");
        assertEquals(Color.BLUE, ellipse.getStroke(), "Il colore del bordo deve essere blu.");
        assertEquals(Color.PURPLE, ellipse.getFill(), "Il colore del riempimento deve essere viola.");
    }

    /**
     * Verifica che l'operazione di "Undo" singola rimuova correttamente
     * l'ultima figura disegnata.
     * <p>
     * Il test:
     * <ul>
     *   <li>Disegna un rettangolo;</li>
     *   <li>Verifica che sia presente nell'area di disegno e nello storico comandi;</li>
     *   <li>Esegue un "Undo" cliccando sul bottone corrispondente;</li>
     *   <li>Verifica che la figura sia stata rimossa e che lo storico sia vuoto.</li>
     * </ul>
     */
    @Test
    public void testSingleUndoRemovesLastShape() {
        interact(() -> controller.createNewRectangle());
        moveTo("#anchorPane").press(MouseButton.PRIMARY);
        moveBy(25, 13);
        release(MouseButton.PRIMARY);
        sleep(300);

        long countBefore = lookup(node -> node instanceof Rectangle)
                .queryAll()
                .stream()
                .filter(r -> r.getStyleClass().isEmpty())
                .count();
        assertEquals(1, countBefore, "Dovrebbe esserci 1 rettangolo prima dell'annullamento.");
        assertEquals(1, controller.getCommandHistory().size(), "Lo storico deve contenere una voce.");

        Button undoButton = lookup("#undoButton").queryButton();
        interact(undoButton::fire);
        sleep(300);

        long countAfter = lookup(node -> node instanceof Rectangle)
                .queryAll()
                .stream()
                .filter(r -> r.getStyleClass().isEmpty())
                .count();
        assertEquals(0, countAfter, "Il rettangolo dovrebbe essere stato rimosso dopo l'annullamento.");
        assertEquals(0, controller.getCommandHistory().size(), "Lo storico dovrebbe essere vuoto dopo l'annullamento.");
        sleep(300);
    }

    /**
     * Verifica che l'esecuzione di più operazioni di "Undo" consecutive
     * rimuova tutte le figure disegnate nell'ordine inverso rispetto a quello di creazione.
     * <p>
     * Il test:
     * <ul>
     *   <li>Disegna un rettangolo, un'ellisse e una linea (in quest’ordine);</li>
     *   <li>Esegue tre "Undo" consecutivi;</li>
     *   <li>Verifica che tutte le figure siano state rimosse e che lo storico sia vuoto.</li>
     * </ul>
     */
    @Test
    public void testMultipleUndoRemovesAllShapesInOrder() {
        interact(() -> controller.createNewRectangle());
        moveTo("#anchorPane").press(MouseButton.PRIMARY);
        moveBy(19, 4);
        release(MouseButton.PRIMARY);
        sleep(150);

        interact(() -> controller.createNewEllipse());
        moveTo("#anchorPane").moveBy(50, 50).press(MouseButton.PRIMARY);
        moveBy(-20, 143);
        release(MouseButton.PRIMARY);
        sleep(150);

        interact(() -> controller.createNewLine());
        moveTo("#anchorPane").moveBy(100, 100).press(MouseButton.PRIMARY);
        moveBy(-15, -5);
        release(MouseButton.PRIMARY);
        sleep(300);

        int totalBefore = controller.getAnchorPane().getChildren().size();
        assertEquals(4, totalBefore, "Dovrebbe esserci 3 figure prima dell'annullamento.");
        assertEquals(3, controller.getCommandHistory().size(), "Lo storico deve contenere tre voci.");

        Button undoButton = lookup("#undoButton").queryButton();
        interact(undoButton::fire);
        sleep(200);

        interact(undoButton::fire);
        sleep(200);

        interact(undoButton::fire);
        sleep(200);

        long shapesRemaining = controller.getAnchorPane().getChildren()
                .stream()
                .filter(n -> n instanceof Shape && n.getStyleClass().isEmpty())
                .count();

        assertEquals(0, shapesRemaining, "Tutte le figure dovrebbero essere state annullate.");
        assertEquals(0, controller.getCommandHistory().size(), "Lo storico dei comandi dovrebbe essere vuoto.");
    }

    /**
     * Verifica che l'esecuzione di un singolo "Undo" in presenza di più figure
     * rimuova soltanto l’ultima figura disegnata, lasciando intatte le altre.
     * <p>
     * Il test:
     * <ul>
     *   <li>Disegna un rettangolo, un'ellisse e una linea (in quest’ordine);</li>
     *   <li>Esegue un solo "Undo";</li>
     *   <li>Verifica che la linea sia stata rimossa, mentre il rettangolo e l'ellisse siano ancora presenti;</li>
     *   <li>Verifica che lo storico contenga i due comandi rimanenti.</li>
     * </ul>
     */
    @Test
    public void testPartialUndoRemovesLastShapeOnly() {
        interact(() -> controller.createNewRectangle());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(10, 90).release(MouseButton.PRIMARY);
        sleep(100);

        interact(() -> controller.createNewEllipse());
        moveTo("#anchorPane").moveBy(-3, 43).press(MouseButton.PRIMARY).moveBy(30, 30).release(MouseButton.PRIMARY);
        sleep(100);

        interact(() -> controller.createNewLine());
        moveTo("#anchorPane").moveBy(1.2, 3.4).press(MouseButton.PRIMARY).moveBy(30, 0).release(MouseButton.PRIMARY);
        sleep(200);

        Button undoButton = lookup("#undoButton").queryButton();
        interact(undoButton::fire);
        sleep(200);

        boolean linePresent = lookup(node -> node instanceof Line)
                .queryAll()
                .stream()
                .anyMatch(l -> l.getStyleClass().isEmpty());
        boolean rectPresent = lookup(node -> node instanceof Rectangle)
                .queryAll()
                .stream()
                .anyMatch(r -> r.getStyleClass().isEmpty());
        boolean ellipsePresent = lookup(node -> node instanceof Ellipse)
                .queryAll()
                .stream()
                .anyMatch(e -> e.getStyleClass().isEmpty());

        assertFalse(linePresent, "La linea (ultima) dovrebbe essere stata rimossa.");
        assertTrue(rectPresent, "Il rettangolo dovrebbe essere ancora presente.");
        assertTrue(ellipsePresent, "L'ellisse dovrebbe essere ancora presente.");
        assertEquals(3, controller.getAnchorPane().getChildren().size(), "Dovrebbero rimanere 2 figure nello schermo.");
        assertEquals(2, controller.getCommandHistory().size(), "Dovrebbero rimanere 2 comandi nello storico.");
    }

    /**
     * Testa la funzionalità di "Manda sullo sfondo" (Bring To Back) e il conseguente undo.
     * Il test crea due rettangoli sovrapposti, seleziona quello in primo piano e lo sposta
     * sullo sfondo tramite il menu contestuale. Infine, esegue un'operazione di undo
     * per verificare che la figura ritorni nella sua posizione originale (in primo piano).
     */
    @Test
    @DisplayName("Manda sullo sfondo e undo funzionano correttamente")
    void testBringToBackAndUndo() {

        interact(() -> controller.createNewRectangle());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(70, 40).release(MouseButton.PRIMARY);
        sleep(150);

        interact(() -> controller.createNewRectangle());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(90, 30).release(MouseButton.PRIMARY);
        sleep(150);

        interact(() -> lookup("#selectButton").queryButton().fire());
        moveBy(-30, -20).clickOn(MouseButton.PRIMARY);
        sleep(50);

        moveBy(0, 0).clickOn(MouseButton.SECONDARY);
        sleep(100);

        clickOn("Cambia colore riempimento");
        interact(() -> controller.changeFillColor(Color.BLUE));
        sleep(1000);

        Rectangle blueRect = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> r.getFill().equals(Color.BLUE))
                .findFirst()
                .orElse(null);
        assertNotNull(blueRect, "Nessun rettangolo ha il riempimento blue dopo il cambio.");

        moveBy(3, 3).clickOn(MouseButton.SECONDARY);
        sleep(100);
        rightClickOn(blueRect);
        clickOn("Manda sullo sfondo");
        sleep(5000);

        Node lastNode = controller.getAnchorPane().getChildren()
                .get(controller.getAnchorPane().getChildren().size() - 1);
        assertNotSame(blueRect, lastNode, "Il rettangolo blu non dovrebbe essere più in primo piano.");

        interact(() -> controller.undoAction());
        sleep(300);

        Rectangle lastRealRectangle = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> (r.getId() == null || r.getId().isBlank()) && r.getStrokeDashArray().isEmpty())
                .reduce((first, second) -> second)
                .orElse(null);

        assertSame(blueRect, lastRealRectangle, "Dopo undo il rettangolo blu dovrebbe tornare in primo piano.");
    }

    /**
     * Testa la funzionalità di "Porta in primo piano" (Bring To Front) e il conseguente undo.
     * Il test crea due rettangoli sovrapposti, seleziona quello in secondo piano e lo sposta
     * in primo piano tramite il menu contestuale. Infine, esegue un'operazione di undo
     * per verificare che la figura ritorni nella sua posizione originale (in secondo piano).
     */
    @Test
    @DisplayName("Porta in primo piano e undo funzionano correttamente")
    void testBringToFrontAndUndo() {

        interact(() -> controller.createNewRectangle());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(130, 100).release(MouseButton.PRIMARY);
        sleep(150);

        interact(() -> controller.createNewRectangle());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(90, 30).release(MouseButton.PRIMARY);
        sleep(150);

        interact(() -> lookup("#selectButton").queryButton().fire());
        moveBy(-30, -20).clickOn(MouseButton.PRIMARY);
        sleep(50);

        moveBy(0, 0).clickOn(MouseButton.SECONDARY);
        sleep(100);

        clickOn("Cambia colore riempimento");
        interact(() -> controller.changeFillColor(Color.GREEN));
        sleep(1000);

        Rectangle greenRect = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> r.getFill().equals(Color.GREEN))
                .findFirst()
                .orElse(null);
        assertNotNull(greenRect, "Nessun rettangolo ha il riempimento verde dopo il cambio.");

        Rectangle otherRect = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> !r.equals(greenRect))
                .findFirst()
                .orElse(null);
        assertNotNull(otherRect, "Non è stato trovato il secondo rettangolo.");

        moveBy(3, 3).clickOn(MouseButton.SECONDARY);
        sleep(100);
        rightClickOn(otherRect);
        clickOn("Porta in primo piano");
        sleep(500);

        Node lastNode = controller.getAnchorPane().getChildren()
                .get(controller.getAnchorPane().getChildren().size() - 1);
        assertSame(otherRect, lastNode, "Il rettangolo verde dovrebbe essere ora in primo piano.");

        interact(() -> controller.undoAction());
        sleep(300);

        Rectangle lastRealRectangle = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> (r.getId() == null || r.getId().isBlank()) && r.getStrokeDashArray().isEmpty())
                .reduce((first, second) -> second)
                .orElse(null);
        assertSame(greenRect, lastRealRectangle, "Dopo undo il rettangolo verde dovrebbe tornare in primo piano.");
    }

    /**
     * Testa la funzionalità di flip orizzontale e il conseguente undo.
     * Il test crea una linea, la seleziona, applica un flip orizzontale
     * utilizzando il pulsante dedicato, verifica che la proprietà `scaleX` sia -1.0,
     * quindi esegue un'operazione di undo per ripristinare il flip e verifica
     * che `scaleX` ritorni a 1.0.
     */
    @Test
    @DisplayName("Flip orizzontale e undo funzionano correttamente")
    void testHorizontalFlipAndUndo() {

        interact(() -> controller.createNewLine());

        moveTo("#anchorPane").press(MouseButton.PRIMARY);
        moveBy(80, 50).release(MouseButton.PRIMARY);
        sleep(200);

        interact(() -> lookup("#selectButton").queryButton().fire());
        Line realLine = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Line)
                .map(n -> (Line) n)
                .filter(l -> (l.getId() == null || l.getId().isBlank()) && l.getStrokeDashArray().isEmpty())
                .findFirst()
                .orElse(null);
        assertNotNull(realLine, "Linea non trovata.");

        clickOn(realLine);
        sleep(300);

        clickOn("#horizontalFlipButton");
        sleep(500);

        assertEquals(-1.0, realLine.getScaleX(), 0.01, "Il flip orizzontale non è stato applicato sulla linea.");

        interact(() -> controller.undoAction());
        sleep(300);

        Line lastRealLine = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Line)
                .map(n -> (Line) n)
                .filter(l -> (l.getId() == null || l.getId().isBlank()) && l.getStrokeDashArray().isEmpty())
                .reduce((first, second) -> second)
                .orElse(null);
        assertNotNull(lastRealLine, "Linea non trovata dopo undo.");

        assertEquals(1.0, lastRealLine.getScaleX(), 0.01, "Dopo undo il valore di scaleX dovrebbe tornare a 1.");

    }

    //TEST FLIP VERTICALE
    @Test
    @DisplayName("Flip verticale e undo funzionano correttamente")
    void testVerticalFlipAndUndo() {

        interact(() -> controller.createNewLine());

        // Simula il trascinamento del mouse per creare la linea
        moveTo("#anchorPane").press(MouseButton.PRIMARY);
        moveBy(80, 50).release(MouseButton.PRIMARY);
        sleep(200);

        // Attiva la modalità di selezione e seleziona la linea
        interact(() -> lookup("#selectButton").queryButton().fire());
        // Trova la linea "reale" (senza id e senza tratteggio)
        Line realLine = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Line)
                .map(n -> (Line) n)
                .filter(l -> (l.getId() == null || l.getId().isBlank()) && l.getStrokeDashArray().isEmpty())
                .findFirst()
                .orElse(null);
        assertNotNull(realLine, "Linea non trovata.");

        // Clicca esattamente sulla linea
        clickOn(realLine);
        sleep(300); // tempo per far apparire i bottoni

        // Clicca sul pulsante di flip orizzontale
        clickOn("#verticalFlipButton");
        sleep(500);

        // Verifica che scaleX sia diventato -1
        assertEquals(-1.0, realLine.getScaleY(), 0.01, "Il flip verticale non è stato applicato sulla linea.");

        // Undo
        interact(() -> controller.undoAction());
        sleep(300);

        // Trova di nuovo la linea "reale"
        Line lastRealLine = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Line)
                .map(n -> (Line) n)
                .filter(l -> (l.getId() == null || l.getId().isBlank()) && l.getStrokeDashArray().isEmpty())
                .reduce((first, second) -> second)
                .orElse(null);
        assertNotNull(lastRealLine, "Linea non trovata dopo undo.");

        // Verifica che scaleX sia tornato a 1
        assertEquals(1.0, lastRealLine.getScaleY(), 0.01, "Dopo undo il valore di scaleY dovrebbe tornare a 1.");

    }

    /**
     * Testa la rotazione di una figura (rettangolo) di un angolo positivo e il conseguente undo.
     * Il test crea un rettangolo, lo seleziona, inserisce un angolo di rotazione di 45 gradi
     * nel campo di input e verifica che la rotazione sia stata applicata correttamente.
     * Successivamente, esegue due operazioni di undo per assicurarsi che la rotazione
     * venga completamente annullata e la figura torni all'orientamento originale (0 gradi).
     */
    @Test
    @DisplayName("Ruota di un angolo positivo e undo funzionano correttamente")
    void testPositiveRotateAndUndo() {

        interact(() -> controller.createNewRectangle());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(90, 30).release(MouseButton.PRIMARY);
        sleep(150);

        interact(() -> lookup("#selectButton").queryButton().fire());
        Rectangle rect = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> (r.getId() == null || r.getId().isBlank()) && r.getStrokeDashArray().isEmpty())
                .findFirst()
                .orElse(null);
        assertNotNull(rect, "Rettangolo non trovato.");

        clickOn(rect);
        sleep(300);

        clickOn("#rotateArrowButton");
        clickOn("#rotateInputField").write("45").type(KeyCode.ENTER);
        sleep(500);
        double angle = rect.getRotate();
        assertEquals(45.0, angle, 0.01, "La rotazione non è stata applicata correttamente.");

        interact(() -> controller.undoAction());
        sleep(300);

        interact(() -> controller.undoAction());
        sleep(300);

        double restoredAngle = rect.getRotate();
        assertEquals(0.0, restoredAngle, 0.01, "Dopo due undo, l'angolo di rotazione dovrebbe essere 0.");
    }

    //RUOTA DI UN ANGOLO NEGATIVO
    @Test
    @DisplayName("Ruota di un angolo negativo e undo funzionano correttamente")
    void testNegativeRotateAndUndo() {

        interact(() -> controller.createNewRectangle());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(90, 30).release(MouseButton.PRIMARY);
        sleep(150);

        // Attiva la modalità di selezione e seleziona la linea
        interact(() -> lookup("#selectButton").queryButton().fire());
        // Trova la linea "reale" (senza id e senza tratteggio)
        Rectangle rect = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> (r.getId() == null || r.getId().isBlank()) && r.getStrokeDashArray().isEmpty())
                .findFirst()
                .orElse(null);
        assertNotNull(rect, "Rettangolo non trovato.");

        // Clicca esattamente sulla linea
        clickOn(rect);
        sleep(300); // tempo per far apparire i bottoni

        clickOn("#rotateArrowButton"); // Mostra il campo input
        clickOn("#rotateInputField").write("-73.8").type(KeyCode.ENTER); // Inserisce 45°
        sleep(500);
        // Verifica che scaleX sia diventato -1
        double angle = rect.getRotate();
        assertEquals(-73.8, angle, 0.01, "La rotazione non è stata applicata correttamente.");

// Undo primo comando (es. da 45 a 4)
        interact(() -> controller.undoAction());
        sleep(300);

// Undo secondo comando (da 4 a 0)
        interact(() -> controller.undoAction());
        sleep(300);

        interact(() -> controller.undoAction());
        sleep(300);

// Verifica che la rotazione sia tornata a 0
        double restoredAngle = rect.getRotate();
        assertEquals(0.0, restoredAngle, 0.01, "Dopo tre undo, l'angolo di rotazione dovrebbe essere 0.");
    }

    //FLIP VERTICALE E RUOTA
    @Test
    @DisplayName("Flip verticale, ruota e undo funzionano correttamente")
    void testVerticalFlipAndRotateAndUndo() {

        interact(() -> controller.createNewLine());

        moveTo("#anchorPane").press(MouseButton.PRIMARY);
        moveBy(80, 50).release(MouseButton.PRIMARY);
        sleep(200);

        // Attiva la modalità di selezione e seleziona la linea
        interact(() -> lookup("#selectButton").queryButton().fire());
        // Trova la linea "reale" (senza id e senza tratteggio)
        Line realLine = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Line)
                .map(n -> (Line) n)
                .filter(l -> (l.getId() == null || l.getId().isBlank()) && l.getStrokeDashArray().isEmpty())
                .findFirst()
                .orElse(null);
        assertNotNull(realLine, "Linea non trovata.");

        // Clicca esattamente sulla linea
        clickOn(realLine);
        sleep(300); // tempo per far apparire i bottoni

        // Clicca sul pulsante di flip orizzontale
        clickOn("#verticalFlipButton");
        sleep(500);

        // Verifica che scaleX sia diventato -1
        assertEquals(-1.0, realLine.getScaleY(), 0.01, "Il flip verticale non è stato applicato sulla linea.");

        clickOn(realLine);
        sleep(300); // tempo per far apparire i bottoni

        clickOn("#rotateArrowButton"); // Mostra il campo input
        clickOn("#rotateInputField").write("-57.3").type(KeyCode.ENTER); // Inserisce 45°
        sleep(500);
        // Verifica che scaleX sia diventato -1
        double angle = realLine.getRotate();
        assertEquals(-57.3, angle, 0.01, "La rotazione non è stata applicata correttamente.");

// Undo primo comando (es. da 45 a 4)
        interact(() -> controller.undoAction());
        sleep(300);

// Undo secondo comando (da 4 a 0)
        interact(() -> controller.undoAction());
        sleep(300);

        interact(() -> controller.undoAction());
        sleep(300);

        interact(() -> controller.undoAction());
        sleep(300);

        // Verifica che scaleX sia tornato a 1
        assertEquals(1.0, realLine.getScaleY(), 0.01, "Dopo undo il valore di scaleY dovrebbe tornare a 1.");

// Verifica che la rotazione sia tornata a 0
        double restoredAngle = realLine.getRotate();
        assertEquals(0.0, restoredAngle, 0.01, "Dopo tre undo, l'angolo di rotazione dovrebbe essere 0.");
    }

    //FLIP ORIZZONTALE E RUOTA
    @Test
    @DisplayName("Flip orizzontale, ruota e undo funzionano correttamente")
    void testhHorizontalFlipAndRotateAndUndo() {

        interact(() -> controller.createNewLine());

        moveTo("#anchorPane").press(MouseButton.PRIMARY);
        moveBy(80, 50).release(MouseButton.PRIMARY);
        sleep(200);

        // Attiva la modalità di selezione e seleziona la linea
        interact(() -> lookup("#selectButton").queryButton().fire());
        // Trova la linea "reale" (senza id e senza tratteggio)
        Line realLine = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Line)
                .map(n -> (Line) n)
                .filter(l -> (l.getId() == null || l.getId().isBlank()) && l.getStrokeDashArray().isEmpty())
                .findFirst()
                .orElse(null);
        assertNotNull(realLine, "Linea non trovata.");

        // Clicca esattamente sulla linea
        clickOn(realLine);
        sleep(300); // tempo per far apparire i bottoni

        // Clicca sul pulsante di flip orizzontale
        clickOn("#horizontalFlipButton");
        sleep(500);

        // Verifica che scaleX sia diventato -1
        assertEquals(-1.0, realLine.getScaleX(), 0.01, "Il flip orizzontale non è stato applicato sulla linea.");

        clickOn(realLine);
        sleep(300); // tempo per far apparire i bottoni

        clickOn("#rotateArrowButton"); // Mostra il campo input
        clickOn("#rotateInputField").write("87.2").type(KeyCode.ENTER); // Inserisce 45°
        sleep(500);
        // Verifica che scaleX sia diventato -1
        double angle = realLine.getRotate();
        assertEquals(87.2, angle, 0.01, "La rotazione non è stata applicata correttamente.");

// Undo primo comando (es. da 45 a 4)
        interact(() -> controller.undoAction());
        sleep(300);

// Undo secondo comando (da 4 a 0)
        interact(() -> controller.undoAction());
        sleep(300);

        interact(() -> controller.undoAction());
        sleep(300);

        interact(() -> controller.undoAction());
        sleep(300);

        assertEquals(1.0, realLine.getScaleX(), 0.01, "Dopo undo il valore di scaleY dovrebbe tornare a 1.");

        double restoredAngle = realLine.getRotate();
        assertEquals(0.0, restoredAngle, 0.01, "Dopo tre undo, l'angolo di rotazione dovrebbe essere 0.");
    }

    @Test
    @DisplayName("Resize di un'ellisse tramite maniglia bottom-right e undo funzionano correttamente")
    void testEllipseResizeBottomRightAndUndo() {
        // 1. Crea un'ellisse
        interact(() -> controller.createNewEllipse());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(100, 40).release(MouseButton.PRIMARY);
        sleep(150);

        // 2. Attiva la modalità selezione
        interact(() -> lookup("#selectButton").queryButton().fire());

        // 3. Trova l'ellisse "reale" (senza id e senza tratteggio)
        Ellipse ellipse = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Ellipse)
                .map(n -> (Ellipse) n)
                .filter(e -> (e.getId() == null || e.getId().isBlank()))
                .findFirst()
                .orElse(null);
        assertNotNull(ellipse, "Ellisse non trovata.");

        // 4. Clicca sull'ellisse per selezionarla
        clickOn(ellipse);
        sleep(300); // tempo per far apparire il tratteggio e le maniglie

        // 5. Salva dimensioni originali
        double originalRx = ellipse.getRadiusX();
        double originalRy = ellipse.getRadiusY();

        // 6. Trova la maniglia bottom-right
        Rectangle handle = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> "resize-bottom-right".equals(r.getId()))
                .findFirst()
                .orElse(null);
        assertNotNull(handle, "Maniglia resize-bottom-right non trovata.");

        // 7. Simula il drag della maniglia in basso a destra
        moveTo(handle).press(MouseButton.PRIMARY).moveBy(40, 30).release(MouseButton.PRIMARY);
        sleep(400);

        // 8. Verifica che i raggi siano aumentati
        assertTrue(ellipse.getRadiusX() > originalRx, "Il raggio X dell'ellisse non è aumentato.");
        assertTrue(ellipse.getRadiusY() > originalRy, "Il raggio Y dell'ellisse non è aumentato.");

        // 9. Undo del resize
        interact(() -> controller.undoAction());
        sleep(300);

        // 10. Verifica che i raggi siano tornati esattamente come prima
        assertEquals(originalRx, ellipse.getRadiusX(), 0.1, "Dopo undo, il raggio X deve tornare al valore iniziale.");
        assertEquals(originalRy, ellipse.getRadiusY(), 0.1, "Dopo undo, il raggio Y deve tornare al valore iniziale.");
    }

    @Test
    @DisplayName("Resize di un'ellisse tramite maniglia top-left e undo funzionano correttamente")
    void testEllipseResizeTopLeftAndUndo() {
        // 1. Crea un'ellisse
        interact(() -> controller.createNewEllipse());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(100, 40).release(MouseButton.PRIMARY);
        sleep(150);

        // 2. Attiva la modalità selezione
        interact(() -> lookup("#selectButton").queryButton().fire());

        // 3. Trova l'ellisse "reale" (senza id e senza tratteggio)
        Ellipse ellipse = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Ellipse)
                .map(n -> (Ellipse) n)
                .filter(e -> (e.getId() == null || e.getId().isBlank()))
                .findFirst()
                .orElse(null);
        assertNotNull(ellipse, "Ellisse non trovata.");

        // 4. Clicca sull'ellisse per selezionarla
        clickOn(ellipse);
        sleep(300); // tempo per far apparire il tratteggio e le maniglie

        // 5. Salva dimensioni originali
        double originalRx = ellipse.getRadiusX();
        double originalRy = ellipse.getRadiusY();

        // 6. Trova la maniglia top-left
        Rectangle handle = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> "resize-top-left".equals(r.getId()))
                .findFirst()
                .orElse(null);
        assertNotNull(handle, "Maniglia resize-top-left non trovata.");

        // 7. Simula il drag della maniglia verso l'alto a sinistra (riduce e sposta)
        moveTo(handle).press(MouseButton.PRIMARY).moveBy(-30, -20).release(MouseButton.PRIMARY);
        sleep(400);

        // 8. Verifica che i raggi siano aumentati (perché si allarga verso sinistra/sopra)
        assertTrue(ellipse.getRadiusX() > originalRx, "Il raggio X non è aumentato come atteso.");
        assertTrue(ellipse.getRadiusY() > originalRy, "Il raggio Y non è aumentato come atteso.");

        // 10. Undo del resize
        interact(() -> controller.undoAction());
        sleep(300);

        // 11. Verifica che i raggi e il centro siano tornati esattamente come prima
        assertEquals(originalRx, ellipse.getRadiusX(), 0.1, "Dopo undo, il raggio X deve tornare al valore iniziale.");
        assertEquals(originalRy, ellipse.getRadiusY(), 0.1, "Dopo undo, il raggio Y deve tornare al valore iniziale.");
    }

    @Test
    @DisplayName("Resize di un'ellisse tramite maniglia bottom-right per rimpicciolire e undo funzionano correttamente")
    void testEllipseResizeBottomRightShrinkAndUndo() {
        // 1. Crea un'ellisse
        interact(() -> controller.createNewEllipse());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(150, 60).release(MouseButton.PRIMARY);
        sleep(150);

        // 2. Attiva la modalità selezione
        interact(() -> lookup("#selectButton").queryButton().fire());

        // 3. Trova l'ellisse reale
        Ellipse ellipse = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Ellipse)
                .map(n -> (Ellipse) n)
                .filter(e -> e.getId() == null || e.getId().isBlank())
                .findFirst()
                .orElse(null);
        assertNotNull(ellipse, "Ellisse non trovata.");

        // 4. Clicca sull'ellisse per selezionarla
        clickOn(ellipse);
        sleep(300);

        // 5. Salva dimensioni originali
        double originalRx = ellipse.getRadiusX();
        double originalRy = ellipse.getRadiusY();

        // 6. Trova la maniglia bottom-right
        Rectangle handle = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> "resize-bottom-right".equals(r.getId()))
                .findFirst()
                .orElse(null);
        assertNotNull(handle, "Maniglia resize-bottom-right non trovata.");

        // 7. Trascina la maniglia verso l'alto a sinistra (rimpicciolisce)
        moveTo(handle).press(MouseButton.PRIMARY).moveBy(-30, -20).release(MouseButton.PRIMARY);
        sleep(400);

        // 8. Verifica che i raggi siano diminuiti
        assertTrue(ellipse.getRadiusX() < originalRx, "Il raggio X non è diminuito come atteso.");
        assertTrue(ellipse.getRadiusY() < originalRy, "Il raggio Y non è diminuito come atteso.");

        // 10. Undo
        interact(() -> controller.undoAction());
        sleep(300);

        // 11. Verifica che tutto sia tornato com’era
        assertEquals(originalRx, ellipse.getRadiusX(), 0.1, "Dopo undo, il raggio X deve tornare al valore iniziale.");
        assertEquals(originalRy, ellipse.getRadiusY(), 0.1, "Dopo undo, il raggio Y deve tornare al valore iniziale.");
    }

    /**
     * Classe che racchiude i test relativi alla strategia di disegno delle linee.
     * Verifica il comportamento della preview durante il drag, la creazione della figura
     * definitiva, e i casi limite legati a clic o trascinamenti troppo brevi.
     */
    @Nested
    @DisplayName("Tests per la strategia Line")
    class LineTests {

        /**
         * Inizializza la strategia di disegno della linea prima di ogni test,
         * impostando il controller per la creazione di nuove linee.
         */
        @BeforeEach
        void setup() {
            interact(() -> controller.createNewLine());
        }

        /**
         * Verifica che durante il trascinamento venga mostrata una linea di anteprima
         * (preview) visibile, tratteggiata, e non salvata nello storico dei comandi.
         */
        @Test
        public void testPreviewIsVisibleDashedAndNotSavedDuringDrag() {
            interact(() -> controller.createNewLine());

            moveTo("#anchorPane").press(MouseButton.PRIMARY);
            moveBy(2, 2.9);

            boolean previewVisible = lookup(".preview-line")
                    .queryAll()
                    .stream()
                    .map(node -> (Line) node)
                    .anyMatch(l -> l.getStartX() > 0 && l.getStartY() > 0);
            assertTrue(previewVisible, "La preview non è visibile durante il trascinamento.");

            boolean isDashed = lookup(".preview-line")
                    .queryAll()
                    .stream()
                    .map(node -> (Line) node)
                    .anyMatch(l -> l.getStrokeDashArray().contains(4.0));
            assertTrue(isDashed, "La preview non è tratteggiata.");

            assertTrue(controller.getCommandHistory().isEmpty(), "La preview non deve essere nel command history.");
        }


        /**
         * Verifica che, al rilascio del mouse dopo un trascinamento sufficiente,
         * la preview venga rimossa e venga creata una figura definitiva persistente
         * (non tratteggiata) nello storico dei comandi.
         */
        @Test
        public void testPreviewRemovedAndFinalShapeCreatedAfterRelease() {
            moveTo("#anchorPane").press(MouseButton.PRIMARY);
            moveBy(-180, -93);
            release(MouseButton.PRIMARY);
            sleep(300);

            boolean previewStillPresent = lookup(".preview-line")
                    .queryAll()
                    .stream()
                    .map(node -> (Line) node)
                    .anyMatch(l -> l.getStrokeDashArray().contains(4.0));
            assertFalse(previewStillPresent, "La preview non è stata rimossa dopo il rilascio.");

            boolean finalShapePresent = lookup(node -> node instanceof Line)
                    .queryAll()
                    .stream()
                    .map(node -> (Line) node)
                    .anyMatch(l -> l.getStrokeDashArray().isEmpty());
            assertTrue(finalShapePresent, "La figura finale non è stata creata dopo il rilascio.");
            assertEquals(1, controller.getCommandHistory().size(), "Dovrebbe esserci un comando nello storico.");
        }

        /**
         * Verifica che un semplice clic (senza trascinamento) non generi né una preview
         * né una figura definitiva, né venga salvato alcun comando.
         */
        @Test
        public void testClickTooSmallDoesNotCreateShape() {
            moveTo("#anchorPane").press(MouseButton.PRIMARY);
            release(MouseButton.PRIMARY);
            sleep(300);

            boolean previewPresent = lookup(".preview-line").tryQuery().isPresent();
            assertFalse(previewPresent, "Non dovrebbe esistere una preview dopo un click minimo.");

            boolean shapeCreated = lookup(node -> node instanceof Line)
                    .queryAll()
                    .stream()
                    .map(node -> (Line) node)
                    .anyMatch(l -> l.getStyleClass().isEmpty()
                            && Math.hypot(l.getEndX() - l.getStartX(), l.getEndY() - l.getStartY()) >= MIN_LENGTH);
            assertFalse(shapeCreated, "Non dovrebbe essere creata alcuna figura.");
            assertEquals(0, controller.getCommandHistory().size(), "Non deve essere salvato alcun comando.");
        }

        /**
         * Verifica che un trascinamento troppo breve, con distanza inferiore alla soglia minima,
         * non produca alcuna linea definitiva e non venga registrato alcun comando.
         */
        @Test
        public void testTooSmallDragDoesNotCreateShape() {
            moveTo("#anchorPane").press(MouseButton.PRIMARY);
            moveBy(0.99, 0);
            release(MouseButton.PRIMARY);
            sleep(300);

            boolean shapeCreated = lookup(node -> node instanceof Line)
                    .queryAll()
                    .stream()
                    .map(node -> (Line) node)
                    .anyMatch(l -> l.getStyleClass().isEmpty() &&
                            Math.hypot(l.getEndX() - l.getStartX(), l.getEndY() - l.getStartY()) >= 1.0);

            assertFalse(shapeCreated, "Non dovrebbe essere creata alcuna linea con lunghezza inferiore alla soglia minima.");
            assertEquals(0, controller.getCommandHistory().size(), "Nessun comando dovrebbe essere salvato.");
        }

        /**
         * Verifica che una linea venga creata anche se il rilascio del mouse
         * avviene ben oltre i limiti dell’area visibile.
         */
        @Test
        public void testLineCreatedOutsideBounds() {
            moveTo("#anchorPane").moveBy(50, 50).press(MouseButton.PRIMARY);
            moveBy(-1000, 2500);
            release(MouseButton.PRIMARY);
            sleep(300);

            long lines = lookup(node -> node instanceof Line)
                    .queryAll()
                    .stream()
                    .filter(e -> e.getStyleClass().isEmpty())
                    .count();

            assertEquals(1, lines, "La linea dovrebbe essere stata creata anche con rilascio fuori area.");
            assertEquals(1, controller.getCommandHistory().size(), "Il comando dovrebbe essere salvato.");
        }
    }

    /**
     * Classe che racchiude i test relativi alla strategia di disegno dei rettangoli.
     * Verifica il comportamento della preview durante il drag, la creazione della figura
     * definitiva, e i casi limite legati a clic o trascinamenti troppo brevi.
     */
    @Nested
    @DisplayName("Tests per la strategia Rectangle")
    class RectangleTests {

        /**
         * Inizializza la strategia di disegno del rettangolo prima di ogni test.
         */
        @BeforeEach
        void setup() {
            interact(() -> controller.createNewRectangle());
        }

        /**
         * Verifica che durante il trascinamento venga mostrata una preview visibile e tratteggiata,
         * e che non venga salvato alcun comando nello storico.
         */
        @Test
        public void testPreviewIsVisibleDashedAndNotSavedDuringDrag() {
            moveTo("#anchorPane").press(MouseButton.PRIMARY);
            moveBy(45, 39);

            boolean previewVisible = lookup(".preview-rect")
                    .queryAll()
                    .stream()
                    .map(node -> (Rectangle) node)
                    .anyMatch(r -> r.getWidth() > 0 && r.getHeight() > 0);
            assertTrue(previewVisible, "La preview non è visibile durante il trascinamento.");

            boolean isDashed = lookup(".preview-rect")
                    .queryAll()
                    .stream()
                    .map(node -> (Rectangle) node)
                    .anyMatch(r -> r.getStrokeDashArray().contains(4.0));
            assertTrue(isDashed, "La preview non è tratteggiata.");
            assertTrue(controller.getCommandHistory().isEmpty(), "La preview non deve essere nel command history.");
        }

        /**
         * Verifica che al rilascio del mouse venga rimossa la preview e venga creata
         * una figura rettangolare definitiva.
         */
        @Test
        public void testPreviewRemovedAndFinalShapeCreatedAfterRelease() {
            moveTo("#anchorPane").press(MouseButton.PRIMARY);
            moveBy(-60, -47);
            release(MouseButton.PRIMARY);
            sleep(300);

            boolean previewStillPresent = lookup(".preview-rect")
                    .queryAll()
                    .stream()
                    .map(node -> (Rectangle) node)
                    .anyMatch(r -> r.getStrokeDashArray().contains(4.0));
            assertFalse(previewStillPresent, "La preview non è stata rimossa dopo il rilascio.");

            boolean finalShapePresent = lookup(node -> node instanceof Rectangle)
                    .queryAll()
                    .stream()
                    .map(node -> (Rectangle) node)
                    .anyMatch(r -> r.getStrokeDashArray().isEmpty());
            assertTrue(finalShapePresent, "La figura finale non è stata creata dopo il rilascio.");

            assertEquals(1, controller.getCommandHistory().size(), "Dovrebbe esserci un comando nello storico.");
        }

        /**
         * Verifica che un clic minimo, senza movimento, non generi una figura né preview.
         */
        @Test
        public void testClickTooSmallDoesNotCreateShape() {
            moveTo("#anchorPane").press(MouseButton.PRIMARY);
            release(MouseButton.PRIMARY);
            sleep(300);

            boolean previewPresent = lookup(".preview-rect").tryQuery().isPresent();
            assertFalse(previewPresent, "Non dovrebbe esistere una preview dopo un click minimo.");

            boolean shapeCreated = lookup(node -> node instanceof Rectangle)
                    .queryAll()
                    .stream()
                    .map(node -> (Rectangle) node)
                    .anyMatch(r -> r.getStyleClass().isEmpty()
                            && r.getWidth() > 1 && r.getHeight() > 1);
            assertFalse(shapeCreated, "Non dovrebbe essere creata alcuna figura.");

            assertEquals(0, controller.getCommandHistory().size(), "Non deve essere salvato alcun comando.");
        }


        /**
         * Verifica che un trascinamento troppo breve non generi la figura e non venga
         * registrato nello storico dei comandi.
         */
        @Test
        public void testTooSmallDragDoesNotCreateShape() {
            moveTo("#anchorPane").press(MouseButton.PRIMARY);
            moveBy(0.99, 0.99);
            release(MouseButton.PRIMARY);
            sleep(300);

            boolean previewPresent = lookup(".preview-rect").tryQuery().isPresent();
            assertFalse(previewPresent, "Non dovrebbe esistere una preview dopo un drag troppo piccolo.");

            boolean shapeCreated = lookup(node -> node instanceof Rectangle)
                    .queryAll()
                    .stream()
                    .map(node -> (Rectangle) node)
                    .anyMatch(r -> r.getStyleClass().isEmpty() &&
                            r.getWidth() >= MIN_DIMENSION && r.getHeight() >= MIN_DIMENSION);
            assertFalse(shapeCreated, "Non dovrebbe essere creata alcuna linea con lunghezza inferiore alla soglia minima.");
            assertEquals(0, controller.getCommandHistory().size(), "Non deve essere salvato alcun comando.");
        }

        /**
         * Verifica che un rettangolo venga creato anche se il rilascio del mouse
         * avviene ben oltre i limiti dell’area visibile.
         */
        @Test
        public void testRectangleCreatedOutsideBounds() {
            moveTo("#anchorPane").moveBy(20, 20).press(MouseButton.PRIMARY);
            moveBy(3000, 3000);
            release(MouseButton.PRIMARY);
            sleep(300);

            long rectangles = lookup(node -> node instanceof Rectangle)
                    .queryAll()
                    .stream()
                    .filter(r -> r.getStyleClass().isEmpty())
                    .count();

            assertEquals(1, rectangles, "Il rettangolo dovrebbe essere stato creato anche con rilascio fuori area.");
            assertEquals(1, controller.getCommandHistory().size(), "Il comando dovrebbe essere stato salvato.");
        }

    }

    /**
     * Classe che racchiude i test relativi alla strategia di disegno delle ellissi.
     * Verifica il comportamento della preview durante il drag, la creazione della figura
     * definitiva, e i casi limite legati a clic o trascinamenti troppo brevi.
     */
    @Nested
    @DisplayName("Tests per la strategia Ellipse")
    class EllipseTests {

        /**
         * Inizializza la strategia di disegno dell’ellisse prima di ogni test.
         */
        @BeforeEach
        void setup() {
            interact(() -> controller.createNewEllipse());
        }

        /**
         * Verifica che durante il trascinamento venga mostrata una preview visibile e tratteggiata,
         * e che non venga salvato nulla nello storico dei comandi.
         */
        @Test
        public void testPreviewIsVisibleDashedAndNotSavedDuringDrag() {
            moveTo("#anchorPane").press(MouseButton.PRIMARY);
            moveBy(70, 70);

            boolean previewVisible = lookup(".preview-ellipse")
                    .queryAll()
                    .stream()
                    .map(node -> (Ellipse) node)
                    .anyMatch(e -> e.getRadiusX() > 0 && e.getRadiusY() > 0);
            assertTrue(previewVisible, "La preview non è visibile durante il trascinamento.");

            boolean isDashed = lookup(".preview-ellipse")
                    .queryAll()
                    .stream()
                    .map(node -> (Ellipse) node)
                    .anyMatch(e -> e.getStrokeDashArray().contains(4.0));
            assertTrue(isDashed, "La preview non è tratteggiata.");
            assertTrue(controller.getCommandHistory().isEmpty(), "La preview non deve essere nel command history.");
        }

        /**
         * Verifica che al rilascio del mouse la preview venga rimossa
         * e venga disegnata la figura definitiva.
         */
        @Test
        public void testPreviewRemovedAndFinalShapeCreatedAfterRelease() {
            moveTo("#anchorPane").press(MouseButton.PRIMARY);
            moveBy(-5.9, -8.7);
            release(MouseButton.PRIMARY);
            sleep(300);

            boolean previewStillPresent = lookup(".preview-ellipse")
                    .queryAll()
                    .stream()
                    .map(node -> (Ellipse) node)
                    .anyMatch(e -> e.getStrokeDashArray().contains(4.0));
            assertFalse(previewStillPresent, "La preview non è stata rimossa dopo il rilascio.");

            boolean finalShapePresent = lookup(node -> node instanceof Ellipse)
                    .queryAll()
                    .stream()
                    .map(node -> (Ellipse) node)
                    .anyMatch(e -> e.getStrokeDashArray().isEmpty());
            assertTrue(finalShapePresent, "La figura finale non è stata creata dopo il rilascio.");
            assertEquals(1, controller.getCommandHistory().size(), "Dovrebbe esserci un comando nello storico.");
        }

        /**
         * Verifica che un clic minimo non generi anteprima né figura finale.
         */
        @Test
        public void testClickTooSmallDoesNotCreateShape() {
            moveTo("#anchorPane").press(MouseButton.PRIMARY);
            release(MouseButton.PRIMARY);
            sleep(300);

            boolean previewPresent = lookup(".preview-ellipse").tryQuery().isPresent();
            assertFalse(previewPresent, "Non dovrebbe esistere una preview dopo un click minimo.");

            boolean shapeCreated = lookup(node -> node instanceof Ellipse)
                    .queryAll()
                    .stream()
                    .map(node -> (Ellipse) node)
                    .anyMatch(e -> e.getStyleClass().isEmpty()
                            && e.getRadiusX() > MIN_DIMENSION && e.getRadiusY() > MIN_DIMENSION);
            assertFalse(shapeCreated, "Non dovrebbe essere creata alcuna figura.");
            assertEquals(0, controller.getCommandHistory().size(), "Non deve essere salvato alcun comando.");
        }


        /**
         * Verifica che un trascinamento troppo piccolo non produca la figura né venga registrato un comando.
         */
        @Test
        public void testTooSmallDragDoesNotCreateShape() {
            moveTo("#anchorPane").press(MouseButton.PRIMARY);
            moveBy(1, 1);
            release(MouseButton.PRIMARY);
            sleep(300);

            boolean previewPresent = lookup(".preview-ellipse").tryQuery().isPresent();
            assertFalse(previewPresent, "Non dovrebbe esistere una preview dopo un drag troppo piccolo.");

            boolean shapeCreated = lookup(node -> node instanceof Ellipse)
                    .queryAll()
                    .stream()
                    .map(node -> (Ellipse) node)
                    .anyMatch(e -> e.getStyleClass().isEmpty() &&
                            e.getRadiusX() >= MIN_DIMENSION && e.getRadiusY() >= MIN_DIMENSION);

            assertFalse(shapeCreated, "Non dovrebbe essere creata alcuna linea con lunghezza inferiore alla soglia minima.");
            assertEquals(0, controller.getCommandHistory().size(), "Non deve essere salvato alcun comando.");
        }

        /**
         * Verifica che un'ellisse venga creata anche se il rilascio del mouse
         * avviene ben oltre i limiti dell’area visibile.
         */
        @Test
        public void testEllipseCreatedOutsideBounds() {
            moveTo("#anchorPane").moveBy(50, 50).press(MouseButton.PRIMARY);
            moveBy(2000, 2500);
            release(MouseButton.PRIMARY);
            sleep(300);

            long ellipses = lookup(node -> node instanceof Ellipse)
                    .queryAll()
                    .stream()
                    .filter(e -> e.getStyleClass().isEmpty())
                    .count();

            assertEquals(1, ellipses, "L'ellisse dovrebbe essere stata creata anche con rilascio fuori area.");
            assertEquals(1, controller.getCommandHistory().size(), "Il comando dovrebbe essere salvato.");
        }


    }

    /**
     * Classe che racchiude i test relativi alle operazioni sui file.
     * Verifica il comportamento delle operazioni di salvataggio e ripristino di un disegno.
     */
    @Nested
    @DisplayName("Tests per le operazioni su file")
    class FileTest {
        /**
         * Test che verifica l'apertura di un disegno da file tramite selezione manuale da file system.
         * Il test apre la finestra di dialogo del {@link javafx.stage.FileChooser}, consente all'utente
         * di selezionare un file `.json` valido, e poi verifica che il canvas (AnchorPane) non sia vuoto.
         * Requisito: l'utente deve selezionare manualmente un file valido durante l'esecuzione del test.
         */
        @Test
        public void testOpenDrawingFromFile() {
            interact(() -> {
                controller.openDrawingFromFile();
            });

            AnchorPane anchorPane = lookup("#anchorPane").queryAs(AnchorPane.class);
            assertNotNull(anchorPane, "AnchorPane non trovato!");
            assertFalse(anchorPane.getChildren().isEmpty(), "AnchorPane è vuoto dopo il caricamento!");
        }

        /**
         * Test che verifica il salvataggio di un disegno su file.*
         * <p>Il test crea alcune forme (ellissi e un rettangolo),
         * le salva in un file tramite il comando {@code SaveCommand},,
         * e controlla che il file sia stato creato correttamente e non sia vuoto.</p>*,
         *
         * @throws Exception se si verifica un errore durante il salvataggio.
         */
        @Test
        public void testSaveDrawingToFile() throws Exception {
            List<ShapeInterface> shapes = new ArrayList<>();
            shapes.add(new EllipseShape(100, 100, 40, 20, null, null));
            shapes.add(new EllipseShape(50, 170, 65, 20, null, null));
            shapes.add(new RectShape(80, 340, 65, 70, Color.BLUE, Color.GRAY));

            File tempFile = new File("test_disegno.json");
            if (tempFile.exists()) tempFile.delete();

            interact(() -> {
                SaveCommand saveCommand = new SaveCommand(shapes, tempFile);
                saveCommand.execute();
            });

            assertTrue(tempFile.exists(), "Il file non è stato creato!");
            assertTrue(tempFile.length() > 0, "Il file salvato è vuoto!");

        }
    }

    /**
     * Classe che racchiude i test relativi al menu contestuale in modalità selezione.
     * Verifica il comportamento delle opzioni di copia, incolla, taglia, modifica colore,
     * spostamento e cancellazione, e la corretta integrazione con la funzionalità di undo.
     */
    @Nested
    @DisplayName("Tests per il menu contestuale in modalità selezione")
    class ContextMenuTests {

        @BeforeEach
        void setup() {
            interact(() -> {
                controller.getAnchorPane().getChildren().clear();

                controller.getCommandHistory().clear();
            });

            interact(() -> controller.createNewRectangle());
            moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(70, 40).release(MouseButton.PRIMARY);
            sleep(150);

            interact(() -> lookup("#selectButton").queryButton().fire());
            moveBy(-30, -20).clickOn(MouseButton.PRIMARY);
            sleep(50);

            moveBy(0, 0).clickOn(MouseButton.SECONDARY);
            sleep(100);
        }


        /**
         * Verifica che le operazioni di copia, incolla e undo funzionino correttamente.
         * Il test simula la copia di una forma, l'incolla, verificando che siano presenti due forme,
         * e poi esegue l'undo per accertarsi che solo la forma originale rimanga.
         */
        @Test
        @DisplayName("Copia, incolla e undo funzionano correttamente")
        void testCopyPasteAndUndo() {
            clickOn("Copia forma");
            moveBy(30, 30).clickOn(MouseButton.SECONDARY);
            clickOn("Incolla forma");

            long count = controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle)
                    .count();
            assertEquals(2, count, "Dovrebbero esserci due rettangoli dopo copia/incolla.");

            interact(() -> controller.undoAction());
            sleep(200);

            boolean onlyOriginalShapeRemains = lookup(node -> node instanceof Rectangle)
                    .queryAll()
                    .stream()
                    .map(node -> (Rectangle) node)
                    .anyMatch(r ->
                            (r.getId() == null || r.getId().isBlank()) && r.getStrokeDashArray().isEmpty()
                    );

            assertTrue(onlyOriginalShapeRemains, "Dopo undo dovrebbe restare solo il rettangolo originale.");
        }


        /**
         * Verifica che le operazioni di taglia, incolla e undo funzionino correttamente.
         * Il test simula il taglio di una forma, l'incolla, verificando che sia presente una sola forma (quella "ricollocata"),
         * e poi esegue l'undo per accertarsi che nessuna forma rimanga sull'area di disegno.
         */
        @Test
        @DisplayName("Taglia, incolla e undo funzionano correttamente")
        void testCutPasteAndUndo() {
            clickOn("Taglia forma");
            moveBy(30, 30).clickOn(MouseButton.SECONDARY);
            clickOn("Incolla forma");

            long count = controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle).count();
            assertEquals(1, count, "Dovrebbe esserci un rettangolo dopo taglia/incolla.");

            interact(() -> controller.undoAction());
            sleep(200);

            long countAfterUndo = controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle).count();
            assertEquals(0, countAfterUndo, "Dopo undo non dovrebbe restare alcuna forma.");
        }

        /**
         * Verifica che lo spostamento di una figura e la successiva operazione di undo
         * ripristinino correttamente la posizione originale della figura.
         * Il test registra la posizione iniziale di un rettangolo, lo trascina per spostarlo,
         * quindi esegue l'undo e verifica che la posizione sia tornata quella di partenza.
         */
        @Test
        @DisplayName("Spostamento della figura e undo ripristina la posizione")
        void testMoveAndUndo() {
            Rectangle rect = (Rectangle) controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle)
                    .findFirst()
                    .orElseThrow();

            double oldX = rect.getLayoutX();
            double oldY = rect.getLayoutY();

            drag(rect, MouseButton.PRIMARY).dropBy(80, 40);
            sleep(300);

            interact(() -> controller.undoAction());
            sleep(200);

            assertEquals(oldX, rect.getLayoutX(), 1.0, "X originale dopo undo");
            assertEquals(oldY, rect.getLayoutY(), 1.0, "Y originale dopo undo");
        }

        /**
         * Verifica che il cambio manuale del colore del contorno (stroke) di una forma
         * e la successiva operazione di undo funzionino correttamente.
         * Il test simula la selezione di una forma e il cambio del colore del contorno a rosso,
         * quindi verifica che la forma abbia il contorno rosso e, dopo l'undo, che non lo sia più.
         */
        @Test
        @DisplayName("Cambio colore contorno manuale e undo funzionano correttamente")
        void testManualStrokeColorChangeAndUndo() {
            clickOn("Cambia colore contorno");

            interact(() -> controller.changeStrokeColor(Color.RED));
            sleep(5000);

            Rectangle target = controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle)
                    .map(n -> (Rectangle) n)
                    .filter(r -> r.getStroke().equals(Color.RED))
                    .findFirst()
                    .orElse(null);
            assertNotNull(target, "Nessuna figura ha il contorno rosso dopo la modifica.");

            interact(() -> controller.undoAction());
            sleep(5000);

            boolean stillRed = controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle)
                    .map(n -> (Rectangle) n)
                    .anyMatch(r -> r.getStroke().equals(Color.RED));
            assertFalse(stillRed, "Dopo undo il contorno non dovrebbe essere più rosso.");
        }

        /**
         * Verifica che il cambio interattivo del colore di riempimento (fill) di una forma
         * e la successiva operazione di undo funzionino correttamente.
         * Il test simula la selezione di una forma e il cambio del colore di riempimento a verde,
         * quindi verifica che la forma abbia il riempimento verde e, dopo l'undo, che non lo sia più.
         */
        @Test
        @DisplayName("Cambio colore riempimento interattivo e undo")
        void testInteractiveFillColorChangeAndUndo() {
            clickOn("Cambia colore riempimento");

            interact(() -> controller.changeFillColor(Color.GREEN));
            sleep(5000);

            Rectangle target = controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle)
                    .map(n -> (Rectangle) n)
                    .filter(r -> r.getFill().equals(Color.GREEN))
                    .findFirst()
                    .orElse(null);
            assertNotNull(target, "Nessuna figura ha il contorno rosso dopo la modifica.");

            interact(() -> controller.undoAction());
            sleep(5000);

            boolean stillRed = controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle)
                    .map(n -> (Rectangle) n)
                    .anyMatch(r -> r.getFill().equals(Color.GREEN));
            assertFalse(stillRed, "Dopo undo il contorno non dovrebbe essere più verde.");
        }

        /**
         * Verifica che il cambio del colore del contorno e del riempimento,
         * seguiti da operazioni di undo successive, ripristino correttamente gli stati precedenti.
         * Il test cambia prima il colore del contorno a blu, poi il colore del riempimento a giallo,
         * e infine esegue due undo consecutivi, verificando che ogni undo annulli l'ultima modifica.
         */
        @Test
        @DisplayName("Cambio colore contorno e riempimento con undo successivi")
        void testStrokeAndFillColorChangeWithUndo() {
            clickOn("Cambia colore contorno");
            interact(() -> controller.changeStrokeColor(Color.BLUE));
            sleep(1000);

            Rectangle blueRect = controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle)
                    .map(n -> (Rectangle) n)
                    .filter(r -> r.getStroke().equals(Color.BLUE))
                    .findFirst()
                    .orElse(null);
            assertNotNull(blueRect, "Nessun rettangolo ha il contorno blue dopo il cambio.");

            rightClickOn(blueRect);
            clickOn("Cambia colore riempimento");
            interact(() -> controller.changeFillColor(Color.YELLOW));
            sleep(5000);

            Rectangle yellowRect = controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle)
                    .map(n -> (Rectangle) n)
                    .filter(r -> r.getFill().equals(Color.YELLOW))
                    .findFirst()
                    .orElse(null);
            assertNotNull(yellowRect, "Nessun rettangolo ha il riempimento giallo dopo il cambio.");

            interact(() -> controller.undoAction());
            sleep(1000);

            boolean stillYellow = controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle)
                    .map(n -> (Rectangle) n)
                    .anyMatch(r -> r.getFill().equals(Color.YELLOW));
            assertFalse(stillYellow, "Dopo il primo undo il riempimento non dovrebbe più essere giallo.");

            interact(() -> controller.undoAction());
            sleep(1000);

            boolean stillBlue = controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle)
                    .map(n -> (Rectangle) n)
                    .anyMatch(r -> r.getStroke().equals(Color.BLUE));
            assertFalse(stillBlue, "Dopo il secondo undo il contorno non dovrebbe più essere blue.");
        }

        /**
         * Verifica che la cancellazione di una figura e la successiva operazione di undo
         * funzionino correttamente, ripristinando la figura eliminata.
         * Il test simula la cancellazione di una forma, verifica che non sia più presente,
         * quindi esegue l'undo e accerta che la forma sia ricomparsa sull'area di disegno.
         */
        @Test
        @DisplayName("Cancella figura e undo funzionano correttamente")
        void testDeleteShapeAndUndo() {
            clickOn("Cancella forma");

            long countAfterDelete = controller.getAnchorPane().getChildren().stream()
                    .filter(n -> n instanceof Rectangle).count();
            assertEquals(0, countAfterDelete, "Dopo la cancellazione non dovrebbe restare alcuna figura.");

            interact(() -> controller.undoAction());
            sleep(200);

            boolean onlyOriginalShapeRemains = lookup(node -> node instanceof Rectangle)
                    .queryAll()
                    .stream()
                    .map(node -> (Rectangle) node)
                    .anyMatch(r ->
                            (r.getId() == null || r.getId().isBlank()) && r.getStrokeDashArray().isEmpty()
                    );

            assertTrue(onlyOriginalShapeRemains, "Dopo undo dovrebbe venire inserito il rettangolo precedentemente cancellato.");
        }


    }

    @Test
    @DisplayName("Allungamento in altezza di un'ellisse tramite maniglia bottom e undo funzionano correttamente")
    void testEllipseStretchHeightBottomAndUndo() {
        // 1. Crea un'ellisse
        interact(() -> controller.createNewEllipse());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(150, 60).release(MouseButton.PRIMARY);
        sleep(150);

        // 2. Attiva la modalità selezione
        interact(() -> lookup("#selectButton").queryButton().fire());

        // 3. Trova l'ellisse reale
        Ellipse ellipse = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Ellipse)
                .map(n -> (Ellipse) n)
                .filter(e -> e.getId() == null || e.getId().isBlank())
                .findFirst()
                .orElse(null);
        assertNotNull(ellipse, "Ellisse non trovata.");

        // 4. Clicca sull'ellisse per selezionarla
        clickOn(ellipse);
        sleep(300);

        // 5. Salva dimensioni originali
        double originalRx = ellipse.getRadiusX();
        double originalRy = ellipse.getRadiusY();

        // 6. Trova la maniglia bottom
        Rectangle handle = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> "resize-bottom".equals(r.getId()))
                .findFirst()
                .orElse(null);
        assertNotNull(handle, "Maniglia resize-bottom non trovata.");

        // 7. Trascina la maniglia verso il basso (allunga in altezza)
        moveTo(handle).press(MouseButton.PRIMARY).moveBy(0, 30).release(MouseButton.PRIMARY);
        sleep(400);

        // 8. Verifica che solo il raggio Y sia aumentato
        assertEquals(originalRx, ellipse.getRadiusX(), 0.1, "Il raggio X non dovrebbe cambiare.");
        assertTrue(ellipse.getRadiusY() > originalRy, "Il raggio Y non è aumentato come atteso.");

        // 9. Undo
        interact(() -> controller.undoAction());
        sleep(300);

        // 10. Verifica che tutto sia tornato com’era
        assertEquals(originalRx, ellipse.getRadiusX(), 0.1, "Dopo undo, il raggio X deve tornare al valore iniziale.");
        assertEquals(originalRy, ellipse.getRadiusY(), 0.1, "Dopo undo, il raggio Y deve tornare al valore iniziale.");
    }

    @Test
    @DisplayName("Compressione in altezza di un'ellisse tramite maniglia top e undo funzionano correttamente")
    void testEllipseCompressHeightTopAndUndo() {
        // 1. Crea un'ellisse
        interact(() -> controller.createNewEllipse());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(150, 60).release(MouseButton.PRIMARY);
        sleep(150);

        // 2. Attiva la modalità selezione
        interact(() -> lookup("#selectButton").queryButton().fire());

        // 3. Trova l'ellisse reale
        Ellipse ellipse = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Ellipse)
                .map(n -> (Ellipse) n)
                .filter(e -> e.getId() == null || e.getId().isBlank())
                .findFirst()
                .orElse(null);
        assertNotNull(ellipse, "Ellisse non trovata.");

        // 4. Clicca sull'ellisse per selezionarla
        clickOn(ellipse);
        sleep(300);

        // 5. Salva dimensioni originali
        double originalRx = ellipse.getRadiusX();
        double originalRy = ellipse.getRadiusY();

        // 6. Trova la maniglia top
        Rectangle handle = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> "resize-top".equals(r.getId()))
                .findFirst()
                .orElse(null);
        assertNotNull(handle, "Maniglia resize-top non trovata.");

        // 7. Trascina la maniglia verso il basso (comprime in altezza)
        moveTo(handle).press(MouseButton.PRIMARY).moveBy(0, 30).release(MouseButton.PRIMARY);
        sleep(400);

        // 8. Verifica che solo il raggio Y sia diminuito
        assertEquals(originalRx, ellipse.getRadiusX(), 0.1, "Il raggio X non dovrebbe cambiare.");
        assertTrue(ellipse.getRadiusY() < originalRy, "Il raggio Y non è diminuito come atteso.");

        // 9. Undo
        interact(() -> controller.undoAction());
        sleep(300);

        // 10. Verifica che tutto sia tornato com’era
        assertEquals(originalRx, ellipse.getRadiusX(), 0.1, "Dopo undo, il raggio X deve tornare al valore iniziale.");
        assertEquals(originalRy, ellipse.getRadiusY(), 0.1, "Dopo undo, il raggio Y deve tornare al valore iniziale.");
    }

    @Test
    @DisplayName("Allungamento in larghezza di un'ellisse tramite maniglia right e undo funzionano correttamente")
    void testEllipseStretchWidthRightAndUndo() {
        // 1. Crea un'ellisse
        interact(() -> controller.createNewEllipse());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(150, 60).release(MouseButton.PRIMARY);
        sleep(150);

        // 2. Attiva modalità selezione
        interact(() -> lookup("#selectButton").queryButton().fire());

        // 3. Trova l'ellisse
        Ellipse ellipse = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Ellipse)
                .map(n -> (Ellipse) n)
                .filter(e -> e.getId() == null || e.getId().isBlank())
                .findFirst()
                .orElse(null);
        assertNotNull(ellipse, "Ellisse non trovata.");

        // 4. Clicca per selezionarla
        clickOn(ellipse);
        sleep(300);

        // 5. Salva dimensioni originali
        double originalRx = ellipse.getRadiusX();
        double originalRy = ellipse.getRadiusY();

        // 6. Trova la maniglia right
        Rectangle handle = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> "resize-right".equals(r.getId()))
                .findFirst()
                .orElse(null);
        assertNotNull(handle, "Maniglia resize-right non trovata.");

        // 7. Trascina la maniglia verso destra (allunga)
        moveTo(handle).press(MouseButton.PRIMARY).moveBy(30, 0).release(MouseButton.PRIMARY);
        sleep(400);

        // 8. Verifica che solo il raggio X sia aumentato
        assertTrue(ellipse.getRadiusX() > originalRx, "Il raggio X non è aumentato come atteso.");
        assertEquals(originalRy, ellipse.getRadiusY(), 0.1, "Il raggio Y non dovrebbe cambiare.");

        // 9. Undo
        interact(() -> controller.undoAction());
        sleep(300);

        // 10. Verifica ripristino
        assertEquals(originalRx, ellipse.getRadiusX(), 0.1);
        assertEquals(originalRy, ellipse.getRadiusY(), 0.1);
    }

    @Test
    @DisplayName("Compressione in larghezza di un'ellisse tramite maniglia left e undo funzionano correttamente")
    void testEllipseCompressWidthLeftAndUndo() {
        // 1. Crea un'ellisse
        interact(() -> controller.createNewEllipse());
        moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(150, 60).release(MouseButton.PRIMARY);
        sleep(150);

        // 2. Attiva modalità selezione
        interact(() -> lookup("#selectButton").queryButton().fire());

        // 3. Trova l'ellisse
        Ellipse ellipse = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Ellipse)
                .map(n -> (Ellipse) n)
                .filter(e -> e.getId() == null || e.getId().isBlank())
                .findFirst()
                .orElse(null);
        assertNotNull(ellipse, "Ellisse non trovata.");

        // 4. Selezionala
        clickOn(ellipse);
        sleep(300);

        // 5. Salva dimensioni originali
        double originalRx = ellipse.getRadiusX();
        double originalRy = ellipse.getRadiusY();

        // 6. Trova la maniglia left
        Rectangle handle = controller.getAnchorPane().getChildren().stream()
                .filter(n -> n instanceof Rectangle)
                .map(n -> (Rectangle) n)
                .filter(r -> "resize-left".equals(r.getId()))
                .findFirst()
                .orElse(null);
        assertNotNull(handle, "Maniglia resize-left non trovata.");

        // 7. Trascina verso destra (comprime)
        moveTo(handle).press(MouseButton.PRIMARY).moveBy(30, 0).release(MouseButton.PRIMARY);
        sleep(400);

        // 8. Verifica che solo il raggio X sia diminuito
        assertTrue(ellipse.getRadiusX() < originalRx, "Il raggio X non è diminuito come atteso.");
        assertEquals(originalRy, ellipse.getRadiusY(), 0.1, "Il raggio Y non dovrebbe cambiare.");

        // 9. Undo
        interact(() -> controller.undoAction());
        sleep(300);

        // 10. Verifica ripristino
        assertEquals(originalRx, ellipse.getRadiusX(), 0.1);
        assertEquals(originalRy, ellipse.getRadiusY(), 0.1);
    }

    /**
     * Classe che racchiude i test relativi alla griglia e allo zoom sull'area di disegno.
     * Verifica la corretta attivazione/disattivazione della griglia, il cambiamento della sua spaziatura,
     * il mantenimento dell'ordine Z della griglia rispetto alle forme e la funzionalità dello zoom.
     */
    @Nested
    @DisplayName("Tests per la griglia e lo zoom")
    class GridZoomTests {
        private Button gridButton;
        private Slider gridSlider;
        private Slider zoomSlider;
        private AnchorPane drawingAnchorPane;

        /**
         * Assicura che la griglia e lo zoom siano in uno stato iniziale conosciuto prima di ogni test.
         * Disattiva la griglia se attiva e resetta lo slider dello zoom al valore predefinito (1.0).
         */
        @BeforeEach
        void setupGridAndZoom() {
            gridButton = lookup("#gridButton").queryButton();
            gridSlider = lookup("#gridSlider").query();
            zoomSlider = lookup("#zoomSlider").query();
            drawingAnchorPane = controller.getAnchorPane();

            interact(() -> {

                if (gridSlider.isVisible()) {
                    gridButton.fire();
                    sleep(100);
                }
                zoomSlider.setValue(1.0);
            });
            sleep(200);
        }

        /**
         * Verifica che cliccando il pulsante della griglia essa si attivi e disattivi correttamente,
         * mostrandosi o nascondendosi, e che lo slider associato segua lo stesso comportamento.
         */
        @Test
        @DisplayName("La griglia si attiva e disattiva correttamente")
        void testToggleGridShowsAndHidesGrid() {
            interact(() -> gridButton.fire());
            sleep(300);
            assertTrue(lookup("#gridImageView").queryAs(ImageView.class).getImage().getUrl().contains("gridon.png"), "L'icona della griglia dovrebbe essere 'gridon.png'");
            assertTrue(gridSlider.isVisible(), "Lo slider della griglia dovrebbe essere visibile quando la griglia è attiva.");
            assertInstanceOf(Pane.class, drawingAnchorPane.getChildren().get(0), "Il primo figlio dovrebbe essere il gridPane.");
            assertTrue(drawingAnchorPane.getChildren().get(0).isVisible(), "Il pannello della griglia dovrebbe essere visibile.");
            assertTrue(((Pane) drawingAnchorPane.getChildren().get(0)).getChildren().size() > 0, "Il pannello della griglia dovrebbe contenere linee della griglia.");

            interact(() -> gridButton.fire());
            sleep(300);

            assertFalse(lookup("#gridImageView").queryAs(ImageView.class).getImage().getUrl().contains("gridon.png"), "L'icona della griglia dovrebbe essere 'gridoff.png'");
            assertFalse(gridSlider.isVisible(), "Lo slider della griglia dovrebbe essere invisibile quando la griglia è disattivata.");
            assertFalse(drawingAnchorPane.getChildren().get(0).isVisible(), "Il pannello della griglia dovrebbe essere invisibile.");
            assertEquals(0, ((Pane) drawingAnchorPane.getChildren().get(0)).getChildren().size(), "Il pannello della griglia non dovrebbe contenere linee della griglia quando disattivato.");
        }

        /**
         * Verifica che la spaziatura delle linee della griglia cambi correttamente
         * in base al valore dello slider della griglia, risultando in un numero diverso di linee.
         */
        @Test
        @DisplayName("La spaziatura della griglia cambia con lo slider")
        void testGridSpacingChangesWithSlider() {
            interact(() -> gridButton.fire());
            sleep(300);

            Pane gridPane = (Pane) drawingAnchorPane.getChildren().get(0);
            int initialLineCount = gridPane.getChildren().size();
            assertTrue(initialLineCount > 0, "La griglia iniziale dovrebbe avere linee.");

            interact(() -> gridSlider.setValue(gridSlider.getMax()));
            sleep(300);
            int largeSpacingLineCount = gridPane.getChildren().size();
            assertTrue(largeSpacingLineCount < initialLineCount, "Una spaziatura maggiore dovrebbe risultare in meno linee della griglia.");

            interact(() -> gridSlider.setValue(gridSlider.getMin()));
            sleep(300);
            int smallSpacingLineCount = gridPane.getChildren().size();
            assertTrue(smallSpacingLineCount > largeSpacingLineCount, "Una spaziatura minore dovrebbe risultare in più linee della griglia.");
        }

        /**
         * Assicura che l'elemento visivo della griglia mantenga il suo ordine Z corretto,
         * apparendo sempre dietro a qualsiasi forma disegnata.
         */
        @Test
        @DisplayName("La griglia rimane dietro le forme disegnate")
        void testGridStaysBehindShapes() {
            interact(() -> gridButton.fire());
            sleep(200);
            interact(() -> controller.createNewRectangle());
            moveTo("#anchorPane").press(MouseButton.PRIMARY).moveBy(50, 50).release(MouseButton.PRIMARY);
            sleep(200);

            javafx.scene.Node gridPaneNode = drawingAnchorPane.getChildren().get(0);
            assertInstanceOf(Pane.class, gridPaneNode, "Il primo figlio dovrebbe essere il pannello della griglia.");
            assertTrue(gridPaneNode.isVisible(), "Il pannello della griglia dovrebbe essere visibile.");

            boolean shapeFoundAfterGrid = false;
            for (int i = 1; i < drawingAnchorPane.getChildren().size(); i++) {
                javafx.scene.Node node = drawingAnchorPane.getChildren().get(i);
                if (node instanceof Rectangle && node.getStyleClass().isEmpty()) {
                    shapeFoundAfterGrid = true;
                    break;
                }
            }
            assertTrue(shapeFoundAfterGrid, "La forma disegnata dovrebbe essere sopra la griglia (a un indice di ordine Z superiore).");
        }


        /**
         * Conferma che il canvas (AnchorPane) inizia con un livello di zoom predefinito di 1.0 (100%).
         */
        @Test
        @DisplayName("Il livello di zoom iniziale è 1.0")
        void testInitialZoomLevelIsOne() {
            assertEquals(1.0, drawingAnchorPane.getScaleX(), 0.001, "La scala X iniziale dovrebbe essere 1.0");
            assertEquals(1.0, drawingAnchorPane.getScaleY(), 0.001, "La scala Y iniziale dovrebbe essere 1.0");
        }

        /**
         * Verifica che manipolando lo slider dello zoom per aumentare il livello di zoom
         * si scali correttamente l'anchorPane.
         */
        @Test
        @DisplayName("Lo zoom in aumenta la scala del canvas")
        void testZoomInIncreasesCanvasScale() {
            interact(() -> zoomSlider.setValue(1.5));
            sleep(300);

            assertEquals(1.5, drawingAnchorPane.getScaleX(), 0.001, "La scala X dovrebbe essere 1.5 dopo lo zoom in");
            assertEquals(1.5, drawingAnchorPane.getScaleY(), 0.001, "La scala Y dovrebbe essere 1.5 dopo lo zoom in");
        }

        /**
         * Verifica che manipolando lo slider dello zoom per diminuire il livello di zoom
         * si scali correttamente l'anchorPane.
         */
        @Test
        @DisplayName("Lo zoom out diminuisce la scala del canvas")
        void testZoomOutDecreasesCanvasScale() {
            interact(() -> zoomSlider.setValue(1.8));
            sleep(100);
            interact(() -> zoomSlider.setValue(1.2));
            sleep(300);

            assertEquals(1.2, drawingAnchorPane.getScaleX(), 0.001, "La scala X dovrebbe essere 1.2 dopo lo zoom out");
            assertEquals(1.2, drawingAnchorPane.getScaleY(), 0.001, "La scala Y dovrebbe essere 1.2 dopo lo zoom out");
        }

        /**
         * Verifica che la griglia rimanga visibile e corretta dopo un cambiamento del livello di zoom.
         */
        @Test
        @DisplayName("La griglia rimane visibile e corretta dopo lo zoom")
        void testGridRemainsCorrectAfterZoom() {
            Button gridButton = lookup("#gridButton").queryButton();
            Slider zoomSlider = lookup("#zoomSlider").query();

            interact(gridButton::fire);
            sleep(100);
            int lineCountBeforeZoom = controller.getAnchorPane().getChildren().get(0).lookupAll(".line").size();

            interact(() -> zoomSlider.setValue(1.8));
            sleep(300);

            int lineCountAfterZoom = controller.getAnchorPane().getChildren().get(0).lookupAll(".line").size();
            assertEquals(lineCountBeforeZoom, lineCountAfterZoom, "Il numero di linee della griglia dovrebbe restare coerente dopo lo zoom.");
        }
    }


}