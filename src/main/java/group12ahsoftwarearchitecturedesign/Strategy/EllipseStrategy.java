package group12ahsoftwarearchitecturedesign.Strategy;

import group12ahsoftwarearchitecturedesign.Creator.ShapeCreator;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;

import java.util.Optional;

/**
 * Strategia di disegno per la creazione di ellissi.
 * Gestisce la logica di inizializzazione, aggiornamento e creazione
 * finale di un'ellisse, inclusa la sua visualizzazione durante il trascinamento.
 */
public class EllipseStrategy implements DrawingStrategy {

    /**
     * Raggio minimo accettabile per creare una figura ellittica visibile.
     */
    private static final double MIN_DIMENSION = 1.0;

    /**
     * Factory method utilizzato per creare la figura definitiva (ellisse).
     */
    private final ShapeCreator creator;

    /**
     * Colore del bordo dell'ellisse.
     */
    private Color strokeColor;

    /**
     * Colore di riempimento dell'ellisse.
     */
    private Color fillColor;

    /**
     * Coordinata X del punto iniziale (pressione del mouse).
     */
    private double startX;

    /**
     * Coordinata Y del punto iniziale (pressione del mouse).
     */
    private double startY;

    /**
     * Oggetto JavaFX usato per mostrare l’anteprima dell’ellisse durante il disegno.
     */
    private Ellipse previewEllipse = null;

    /**
     * Costruttore della strategia. Riceve un oggetto creator per la creazione della figura finale.
     *
     * @param creator il factory method per la creazione dell'ellisse
     */
    public EllipseStrategy(ShapeCreator creator) {
        this.creator = creator;
    }

    /**
     * Imposta il colore del contorno da usare per l'ellisse.
     *
     * @param strokeColor il colore del contorno
     */
    @Override
    public void setStrokeColor(Color strokeColor) {
        this.strokeColor = strokeColor;
    }

    /**
     * Imposta il colore di riempimento da usare per l'ellisse.
     *
     * @param fillColor il colore di riempimento
     */
    @Override
    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
    }

    /**
     * Restituisce la figura di anteprima dell'ellisse attualmente in costruzione.
     *
     * @return il nodo JavaFX che rappresenta l'ellisse di anteprima
     */
    @Override
    public Node getPreviewShape() {
        return previewEllipse;
    }

    /**
     * Gestisce l'inizio del disegno, creando l'ellisse di anteprima e salvando le coordinate iniziali.
     *
     * @param x coordinata X dove è stato premuto il mouse
     * @param y coordinata Y dove è stato premuto il mouse
     */
    @Override
    public void onMousePressed(double x, double y) {
        startX = x;
        startY = y;

        previewEllipse = new Ellipse();
        previewEllipse.setCenterX(x);
        previewEllipse.setCenterY(y);
        previewEllipse.setRadiusX(0);
        previewEllipse.setRadiusY(0);
        previewEllipse.setStroke(strokeColor);
        previewEllipse.setFill(Color.TRANSPARENT); // Nessun riempimento per la preview
        previewEllipse.getStrokeDashArray().addAll(4.0, 4.0); // Tratteggio per indicare preview
        previewEllipse.getStyleClass().add("preview-ellipse");
    }

    /**
     * Aggiorna l'ellisse di anteprima mentre l'utente trascina il mouse.
     * Calcola centro e raggi in base alle coordinate iniziali e attuali.
     *
     * @param x coordinata X corrente del mouse
     * @param y coordinata Y corrente del mouse
     */
    @Override
    public void onMouseDragged(double x, double y) {
        if (previewEllipse != null) {
            double centerX = (startX + x) / 2.0;
            double centerY = (startY + y) / 2.0;
            double radiusX = Math.abs(x - startX) / 2.0;
            double radiusY = Math.abs(y - startY) / 2.0;

            previewEllipse.setCenterX(centerX);
            previewEllipse.setCenterY(centerY);
            previewEllipse.setRadiusX(radiusX);
            previewEllipse.setRadiusY(radiusY);
        }
    }

    /**
     * Conclude il disegno dell'ellisse. Calcola il centro e i raggi
     * in base al punto iniziale (pressione) e al punto finale (rilascio).
     * <p>
     * Se uno dei due raggi è inferiore alla dimensione minima consentita,
     * l’ellisse non viene creata. Altrimenti viene generata e restituita
     * come oggetto {@code ShapeInterface}.
     *
     * @param x coordinata X al rilascio del mouse
     * @param y coordinata Y al rilascio del mouse
     * @return un {@code Optional} contenente la figura finale, oppure {@code Optional.empty()}
     * se l’ellisse ha raggi troppo piccoli per essere accettata
     */
    @Override
    public Optional<ShapeInterface> onMouseReleased(double x, double y) {
        previewEllipse = null;

        double centerX = (startX + x) / 2.0;
        double centerY = (startY + y) / 2.0;
        double radiusX = Math.abs(x - startX) / 2.0;
        double radiusY = Math.abs(y - startY) / 2.0;

        System.out.println("Ellipse released - rX: " + radiusX + ", rY: " + radiusY);

        if (radiusX < MIN_DIMENSION || radiusY < MIN_DIMENSION) {
            System.out.println("Ellisse troppa piccola: non creata");
            return Optional.empty();
        }
        System.out.println("Ellisse valida, creata");

        ShapeInterface shape = creator.createShape(centerX, centerY, radiusX, radiusY, strokeColor, fillColor);
        return Optional.of(shape);
    }
}

