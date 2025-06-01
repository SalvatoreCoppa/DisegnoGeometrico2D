package group12ahsoftwarearchitecturedesign.Strategy;

import group12ahsoftwarearchitecturedesign.Creator.PolygonCreator;
import group12ahsoftwarearchitecturedesign.Creator.ShapeCreator;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Strategia di disegno per la creazione di poligoni con click multipli dell'utente.
 * <p>
 * Utilizza una sequenza di click sinistri per aggiungere punti ai vertici del poligono
 * e un click destro per completare la forma. Durante il disegno, viene mostrata
 * un'anteprima della figura tramite un oggetto {@link Polygon}.
 * </p>
 *
 * <p>
 * Implementa l'interfaccia {@link DrawingStrategy} e segue il pattern Strategy
 * per la gestione dinamica di diverse modalità di disegno.
 * </p>
 *
 * @author
 */
public class PolygonStrategy implements DrawingStrategy {

    /** Lista dei punti (x, y) del poligono */
    private final List<Double> points = new ArrayList<>();

    /** Poligono usato per mostrare l'anteprima durante il disegno */
    private Polygon previewPolygon;

    /** Creatore per istanziare forme concrete */
    private final ShapeCreator creator;

    /** Flag per indicare se si è in fase di disegno */
    private boolean isDrawing = false;

    /**
     * Costruttore della strategia per il disegno di poligoni.
     *
     * @param creator oggetto {@link ShapeCreator} usato per creare la forma finale
     */
    public PolygonStrategy(ShapeCreator creator) {
        this.creator = creator;
    }

    /**
     * Metodo vuoto: non utilizzato per il disegno dei poligoni.
     *
     * @param x coordinata X del mouse
     * @param y coordinata Y del mouse
     */
    @Override
    public void onMousePressed(double x, double y) {
        // Non utilizzato per questa strategia
    }

    /**
     * Metodo vuoto: il trascinamento non è rilevante per il disegno dei poligoni.
     *
     * @param x coordinata X del mouse
     * @param y coordinata Y del mouse
     */
    @Override
    public void onMouseDragged(double x, double y) {
        // Non utilizzato per questa strategia
    }

    /**
     * Metodo non utilizzato per il disegno dei poligoni: tutta la logica è gestita da {@link #handleMouseClick}.
     *
     * @param x coordinata X del mouse
     * @param y coordinata Y del mouse
     * @param strokeColor colore del bordo
     * @param fillColor colore di riempimento
     * @return sempre {@code Optional.empty()}
     */
    @Override
    public Optional<ShapeInterface> onMouseReleased(double x, double y, Color strokeColor, Color fillColor) {
        return Optional.empty();
    }

    /**
     * Gestisce i click del mouse per la costruzione del poligono.
     * <ul>
     *     <li>Con click sinistro, aggiunge un punto alla figura in costruzione.</li>
     *     <li>Con click destro, chiude il poligono se ci sono almeno 3 punti, e restituisce la forma definitiva.</li>
     * </ul>
     *
     * @param x coordinata X del click
     * @param y coordinata Y del click
     * @param button tipo di pulsante premuto (PRIMARY o SECONDARY)
     * @param strokeColor colore del bordo
     * @param fillColor colore di riempimento
     * @return {@code Optional} contenente la forma definitiva se completata, oppure {@code Optional.empty()}
     */
    public Optional<ShapeInterface> handleMouseClick(double x, double y, MouseButton button, Color strokeColor, Color fillColor) {
        if (button == MouseButton.PRIMARY) {

            points.add(x);
            points.add(y);
            isDrawing = true;

            if (previewPolygon == null) {
                previewPolygon = new Polygon();
                previewPolygon.setStroke(Color.GRAY);
                previewPolygon.setFill(Color.color(0, 0, 0, 0.1));
                previewPolygon.setStrokeWidth(2);
            }

            previewPolygon.getPoints().setAll(points);

            return Optional.empty();

        } else if (button == MouseButton.SECONDARY && isDrawing && points.size() >= 6) {
            if (creator instanceof PolygonCreator polygonCreator) {
                ShapeInterface finalShape = polygonCreator.createPolygonShape(new ArrayList<>(points), strokeColor, fillColor);
                points.clear();
                previewPolygon = null;
                isDrawing = false;

                return Optional.of(finalShape);
            }
        }

        return Optional.empty();
    }


    /**
     * Restituisce il nodo JavaFX che rappresenta l'anteprima del poligono in costruzione.
     *
     * @return il nodo di anteprima, oppure {@code null} se non esiste
     */
    @Override
    public Node getPreviewShape() {
        return previewPolygon;
    }

    /**
     * Indica se l'utente è attualmente in fase di disegno del poligono.
     *
     * @return {@code true} se almeno un punto è stato inserito, altrimenti {@code false}
     */
    public boolean isDrawing() {
        return isDrawing;
    }

    /**
     * Annulla il disegno corrente del poligono, resettando tutti i dati temporanei.
     */
    public void cancelDrawing() {
        points.clear();
        previewPolygon = null;
        isDrawing = false;
    }
}
