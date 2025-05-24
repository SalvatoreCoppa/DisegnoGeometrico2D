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
     * Colore del bordo del rettangolo.
     */
    private Color strokeColor;

    /**
     * Colore di riempimento del rettangolo.
     */
    private Color fillColor;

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
     * Imposta il colore del contorno da usare per il rettangolo.
     *
     * @param strokeColor il colore del contorno
     */
    @Override
    public void setStrokeColor(Color strokeColor) {
        this.strokeColor = strokeColor;
    }

    /**
     * Imposta il colore di riempimento da usare per il rettangolo.
     *
     * @param fillColor il colore di riempimento
     */
    @Override
    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
    }

    /**
     * Restituisce la figura di anteprima del rettangolo attualmente in costruzione.
     *
     * @return il nodo JavaFX che rappresenta il rettangolo di anteprima
     */
    @Override
    public Node getPreviewShape() {
        return previewRect;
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
        previewRect.setStroke(strokeColor);
        previewRect.setFill(Color.TRANSPARENT); // la preview non ha riempimento
        previewRect.getStrokeDashArray().addAll(4.0, 4.0); // tratteggio per indicare preview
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
     * @param x coordinata X al rilascio del mouse
     * @param y coordinata Y al rilascio del mouse
     * @return la figura definitiva, oppure {@code Optional.empty()} se la figura è troppo piccola
     */
    @Override
    public Optional<ShapeInterface> onMouseReleased(double x, double y) {
        previewRect = null;

        double px = Math.min(x, startX);
        double py = Math.min(y, startY);
        double pw = Math.abs(x - startX);
        double ph = Math.abs(y - startY);

        if (pw < MIN_DIMENSION || ph < MIN_DIMENSION) {
            System.out.println("Rettangolo troppo piccolo: non creato");
            return Optional.empty();
        }
        System.out.println("Rettangolo valido, creata");

        ShapeInterface shape = creator.createShape(px, py, pw, ph, strokeColor, fillColor);
        return Optional.of(shape);
    }
}

