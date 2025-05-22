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
 */
public class LineStrategy implements DrawingStrategy {

    private final ShapeCreator creator;
    private Color strokeColor;
    private Color fillColor;

    private double startX;
    private double startY;
    private Line previewLine = null;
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
     * Imposta il colore del contorno da usare per la linea.
     *
     * @param strokeColor il colore del contorno
     */
    @Override
    public void setStrokeColor(Color strokeColor) {
        this.strokeColor = strokeColor;
    }

    /**
     * Imposta il colore di riempimento. Nel caso della linea, questo valore non viene utilizzato.
     *
     * @param fillColor il colore di riempimento (ignorato per la linea)
     */
    @Override
    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
    }

    /**
     * Restituisce la figura di anteprima della linea attualmente in costruzione.
     *
     * @return il nodo JavaFX che rappresenta la linea di anteprima
     */
    @Override
    public Node getPreviewShape() {
        return previewLine;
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
        previewLine.setStroke(strokeColor);
        previewLine.getStrokeDashArray().addAll(4.0, 4.0);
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
     * Conclude il disegno. Se i punti iniziale e finale coincidono,
     * non viene creata alcuna figura. Altrimenti viene restituita la linea finale.
     *
     * @param x coordinata X al rilascio del mouse
     * @param y coordinata Y al rilascio del mouse
     * @return la figura definitiva, oppure {@code Optional.empty()} se la figura è troppo piccola
     */
    @Override
    public Optional<ShapeInterface> onMouseReleased(double x, double y) {
        if (!isDrawing) return Optional.empty();
        isDrawing = false;

        if (previewLine != null) {
            previewLine = null;
        }

        if (startX == x && startY == y) {
            return Optional.empty();
        }

        ShapeInterface shape = creator.createShape(startX, startY, x, y, strokeColor, fillColor);
        return Optional.of(shape);
    }
}
