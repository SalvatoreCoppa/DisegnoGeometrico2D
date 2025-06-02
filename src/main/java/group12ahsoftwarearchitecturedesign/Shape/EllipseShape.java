package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;

import java.util.HashMap;
import java.util.Map;

/**
 * La classe {@code EllipseShape} rappresenta una forma geometrica di tipo ellisse.
 * <p>
 * Estende {@code AbstractShape} e implementa l'interfaccia {@code SerializableShape}.
 * Fornisce metodi per la gestione delle proprietà geometriche (centro e raggi),
 * la serializzazione in mappa e la generazione del nodo grafico JavaFX.
 * </p>
 *
 * @author Group12
 * @see AbstractShape
 * @see SerializableShape
 */
public class EllipseShape extends AbstractShape implements SerializableShape {

    private double radiusX;
    private double radiusY;
    private Ellipse ellipse;

    /**
     * Costruttore della classe {@code EllipseShape}.
     *
     * @param centerX     coordinata X del centro dell'ellisse
     * @param centerY     coordinata Y del centro dell'ellisse
     * @param radiusX     raggio orizzontale dell'ellisse
     * @param radiusY     raggio verticale dell'ellisse
     * @param strokeColor colore del contorno
     * @param fillColor   colore di riempimento
     */
    public EllipseShape(double centerX, double centerY, double radiusX, double radiusY, Color strokeColor, Color fillColor) {
        super(centerX, centerY, strokeColor, fillColor);
        this.radiusX = radiusX;
        this.radiusY = radiusY;
    }

    /**
     * Restituisce il raggio orizzontale dell'ellisse.
     *
     * @return il raggio X
     */
    public double getRadiusX() {
        return radiusX;
    }

    /**
     * Imposta il raggio orizzontale dell'ellisse.
     *
     * @param radiusX nuovo raggio X
     */
    public void setRadiusX(double radiusX) {
        this.radiusX = radiusX;
    }

    /**
     * Restituisce il raggio verticale dell'ellisse.
     *
     * @return il raggio Y
     */
    public double getRadiusY() {
        return radiusY;
    }

    /**
     * Imposta il raggio verticale dell'ellisse.
     *
     * @param radiusY nuovo raggio Y
     */
    public void setRadiusY(double radiusY) {
        this.radiusY = radiusY;
    }

    /**
     * Imposta la coordinata X del centro.
     *
     * @param x nuova coordinata X
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Imposta la coordinata Y del centro.
     *
     * @param y nuova coordinata Y
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * Restituisce una rappresentazione serializzabile della forma sotto forma di {@code Map}.
     * <p>
     * Include tipo, coordinate, raggi e colori (in formato stringa).
     * </p>
     *
     * @return mappa contenente i dati della forma
     */
    public Map<String, Object> toSerializableMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("type", "Ellipse");
        map.put("centerX", getX());
        map.put("centerY", getY());
        map.put("radiusX", getRadiusX());
        map.put("radiusY", getRadiusY());
        map.put("rotation", getNode().getRotate());
        map.put("scaleX", getNode().getScaleX());
        map.put("scaleY", getNode().getScaleY());

        if (getStrokeColor() != null) {
            map.put("strokeColor", getStrokeColor().toString());
        } else {
            map.put("strokeColor", "none");
        }

        if (getFillColor() != null) {
            map.put("fillColor", getFillColor().toString());
        } else {
            map.put("fillColor", "none");
        }
        return map;
    }

    /**
     * Restituisce il nodo JavaFX associato a questa forma per il rendering sulla scena.
     * <p>
     * Il nodo viene creato la prima volta che viene richiesto e poi riutilizzato.
     * </p>
     *
     * @return nodo {@code Ellipse} JavaFX
     */
    @Override
    public Node getNode() {
        if (ellipse == null) {
            ellipse = new Ellipse(x, y, radiusX, radiusY);
            this.ellipse.setStroke(getStrokeColor());
            this.ellipse.setFill(getFillColor());
        }
        updateNodePosition();
        return this.ellipse;
    }

    /**
     * Aggiorna la posizione e le dimensioni del nodo grafico {@code Ellipse}
     * in base ai valori correnti delle proprietà della forma.
     * <p>
     * Questo metodo viene chiamato ogni volta che la posizione o i raggi della forma cambiano,
     * per assicurare che il nodo grafico rifletta lo stato aggiornato della forma.
     * </p>
     */
    public void updateNodePosition() {
        if (ellipse != null) {
            ellipse.setCenterX(x);
            ellipse.setCenterY(y);
            ellipse.setRadiusX(radiusX);
            ellipse.setRadiusY(radiusY);
        }
    }

    /**
     * Crea una copia dell'istanza corrente di {@code EllipseShape},
     * replicando tutte le proprietà (posizione, raggi, colori, rotazione e scala).
     *
     * @return una nuova istanza di {@code EllipseShape} con le stesse proprietà
     */
    public ShapeInterface duplicate() {
        EllipseShape copy = new EllipseShape(
                this.x,
                this.y,
                this.getRadiusX(),
                this.getRadiusY(),
                this.getStrokeColor(),
                this.getFillColor()
        );
        copy.setRotation(this.getRotation());
        copy.setScaleX(this.getScaleX());
        copy.setScaleY(this.getScaleY());

        return copy;
    }

    /**
     * Centra l'ellisse alle nuove coordinate specificate.
     * <p>
     * Questo metodo è utile per riallineare la forma rispetto a un punto specifico,
     * senza modificare la dimensione o l'aspetto.
     * </p>
     *
     * @param centerX nuova coordinata X del centro
     * @param centerY nuova coordinata Y del centro
     */
    @Override
    public void centerAt(double centerX, double centerY) {
        setPosition(centerX, centerY);
    }
}
