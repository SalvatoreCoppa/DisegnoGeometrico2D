package group12ahsoftwarearchitecturedesign.Strategy;

import group12ahsoftwarearchitecturedesign.Creator.ShapeCreator;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.Optional;

/**
 * Strategia di disegno per la creazione di rettangoli.
 * Gestisce la logica di inizializzazione, aggiornamento e creazione
 * finale di un rettangolo, inclusa la sua visualizzazione durante il trascinamento.
 * <p>
 * I colori vengono forniti al momento della creazione della figura definitiva;
 * la strategia non li mantiene come stato interno.
 */
public class RectStrategy implements DrawingStrategy {

    /**
     * Dimensione minima accettabile per creare una figura (larghezza o altezza ≥ 1.0).
     */
    private static final double MIN_DIMENSION = 1.0;

    /**
     * Factory method utilizzato per creare la figura definitiva (rettangolo).
     */
    private final ShapeCreator creator;

    /**
     * Coordinata X del punto iniziale di disegno (pressione del mouse).
     */
    private double startX;

    /**
     * Coordinata Y del punto iniziale di disegno (pressione del mouse).
     */
    private double startY;

    /**
     * Oggetto JavaFX per la visualizzazione della figura di anteprima.
     */
    private Rectangle previewRect = null;

    /**
     * Costruttore della strategia. Riceve un oggetto creator per la creazione della figura finale.
     *
     * @param creator il factory method per la creazione del rettangolo
     */
    public RectStrategy(ShapeCreator creator) {
        this.creator = creator;
    }

    /**
     * Gestisce l'inizio del disegno, creando il rettangolo di anteprima e salvando le coordinate iniziali.
     *
     * @param x coordinata X dove è stato premuto il mouse
     * @param y coordinata Y dove è stato premuto il mouse
     */
    @Override
    public void onMousePressed(double x, double y) {
        startX = x;
        startY = y;

        previewRect = new Rectangle();
        previewRect.setX(x);
        previewRect.setY(y);
        previewRect.setWidth(0);
        previewRect.setHeight(0);
        previewRect.setStroke(Color.GRAY); // colore fisso per la preview
        previewRect.setFill(Color.TRANSPARENT);
        previewRect.getStrokeDashArray().addAll(4.0, 4.0);
        previewRect.getStyleClass().add("preview-rect");
    }

    /**
     * Aggiorna il rettangolo di anteprima mentre l'utente trascina il mouse.
     * Calcola posizione e dimensioni in base alle coordinate iniziali e attuali.
     *
     * @param x coordinata X corrente del mouse
     * @param y coordinata Y corrente del mouse
     */
    @Override
    public void onMouseDragged(double x, double y) {
        if (previewRect != null) {
            double px = Math.min(x, startX);
            double py = Math.min(y, startY);
            double pw = Math.abs(x - startX);
            double ph = Math.abs(y - startY);

            previewRect.setX(px);
            previewRect.setY(py);
            previewRect.setWidth(pw);
            previewRect.setHeight(ph);
        }
    }

    /**
     * Conclude il disegno. Se larghezza o altezza risultano inferiori alla soglia minima,
     * non viene creata alcuna figura. Altrimenti viene restituito il rettangolo finale.
     *
     * @param x           coordinata X al rilascio del mouse
     * @param y           coordinata Y al rilascio del mouse
     * @param strokeColor colore del bordo del rettangolo
     * @param fillColor   colore di riempimento del rettangolo
     * @return la figura definitiva, oppure {@code Optional.empty()} se troppo piccola
     */
    @Override
    public Optional<ShapeInterface> onMouseReleased(double x, double y, Color strokeColor, Color fillColor) {
        previewRect = null;

        double px = Math.min(x, startX);
        double py = Math.min(y, startY);
        double pw = Math.abs(x - startX);
        double ph = Math.abs(y - startY);

        if (pw < MIN_DIMENSION || ph < MIN_DIMENSION) {
            return Optional.empty();
        }

        ShapeInterface shape = creator.createShape(px, py, pw, ph, strokeColor, fillColor);
        return Optional.of(shape);
    }

    /**
     * Restituisce il nodo JavaFX del rettangolo di anteprima da visualizzare durante il trascinamento.
     *
     * @return il nodo della figura di anteprima, oppure {@code null} se non presente
     */
    @Override
    public Node getPreviewShape() {
        return previewRect;
    }
}
