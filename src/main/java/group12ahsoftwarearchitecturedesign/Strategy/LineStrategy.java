package group12ahsoftwarearchitecturedesign.Strategy;

import group12ahsoftwarearchitecturedesign.Creator.ShapeCreator;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

import java.util.Optional;

/**
 * Strategia di disegno per la creazione di linee.
 * Gestisce la logica di inizializzazione, aggiornamento e creazione
 * finale di una linea, inclusa la sua visualizzazione durante il trascinamento.
 * <p>
 * Questa strategia non mantiene internamente il colore della linea:
 * i colori sono passati al momento della creazione della figura.
 */
public class LineStrategy implements DrawingStrategy {

    /**
     * Lunghezza minima affinché una linea venga considerata valida e quindi creata.
     */
    private static final double MIN_LENGTH = 1.0;

    /**
     * Factory method per la creazione dell'oggetto linea finale.
     */
    private final ShapeCreator creator;

    /**
     * Coordinata X del punto iniziale della linea.
     */
    private double startX;

    /**
     * Coordinata Y del punto iniziale della linea.
     */
    private double startY;

    /**
     * Oggetto {@code Line} usato per mostrare l’anteprima durante il trascinamento.
     */
    private Line previewLine = null;

    /**
     * Flag che indica se il disegno è in corso.
     */
    private boolean isDrawing = false;

    /**
     * Costruttore della strategia. Riceve un oggetto creator per la creazione della figura finale.
     *
     * @param creator il factory method per la creazione della linea
     */
    public LineStrategy(ShapeCreator creator) {
        this.creator = creator;
    }

    /**
     * Gestisce l'inizio del disegno, creando la linea di anteprima e salvando il punto iniziale.
     *
     * @param x coordinata X dove è stato premuto il mouse
     * @param y coordinata Y dove è stato premuto il mouse
     */
    @Override
    public void onMousePressed(double x, double y) {
        startX = x;
        startY = y;
        isDrawing = true;

        previewLine = new Line();
        previewLine.setStartX(x);
        previewLine.setStartY(y);
        previewLine.setEndX(x);
        previewLine.setEndY(y);
        previewLine.setStroke(Color.GRAY); // colore fisso per la preview
        previewLine.getStrokeDashArray().addAll(4.0, 4.0);
        previewLine.getStyleClass().add("preview-line");
    }

    /**
     * Aggiorna la linea di anteprima mentre l'utente trascina il mouse.
     *
     * @param x coordinata X corrente del mouse
     * @param y coordinata Y corrente del mouse
     */
    @Override
    public void onMouseDragged(double x, double y) {
        if (isDrawing && previewLine != null) {
            previewLine.setEndX(x);
            previewLine.setEndY(y);
        }
    }

    /**
     * Conclude il disegno della linea.
     * Se i punti iniziale e finale coincidono o la lunghezza è inferiore alla soglia minima,
     * non viene creata alcuna figura. Altrimenti viene restituita la linea finale.
     *
     * @param x           coordinata X al rilascio del mouse
     * @param y           coordinata Y al rilascio del mouse
     * @param strokeColor colore del bordo della linea
     * @param fillColor   colore di riempimento (non utilizzato per le linee, ma richiesto dalla firma)
     * @return la figura definitiva, oppure {@code Optional.empty()} se troppo piccola
     */
    @Override
    public Optional<ShapeInterface> onMouseReleased(double x, double y, Color strokeColor, Color fillColor) {
        if (!isDrawing) return Optional.empty();
        isDrawing = false;
        previewLine = null;

        double length = Math.hypot(x - startX, y - startY);
        if (length < MIN_LENGTH) {
            return Optional.empty();
        }

        ShapeInterface shape = creator.createShape(startX, startY, x, y, strokeColor, fillColor);
        return Optional.of(shape);
    }

    /**
     * Restituisce il nodo JavaFX della figura di anteprima (linea tratteggiata).
     *
     * @return il nodo della figura di anteprima, oppure {@code null} se non presente
     */
    @Override
    public Node getPreviewShape() {
        return previewLine;
    }
}
