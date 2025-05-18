package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;

import java.util.HashMap;
import java.util.Map;

/**
 * La classe {@code EllipseShape} rappresenta una forma geometrica di tipo ellisse.
 * <p>
 * Estende {@code AbstractShape} e implementa le interfacce {@code ShapeInterface} e {@code SerializableShape}.
 * Fornisce metodi per la gestione delle proprietà geometriche (centro e raggi),
 * la serializzazione in mappa e la generazione del nodo grafico JavaFX.
 * </p>
 *
 * @author Group12
 * @see AbstractShape
 * @see ShapeInterface
 * @see SerializableShape
 */
public class EllipseShape extends AbstractShape implements ShapeInterface, SerializableShape {

    private double centerX;
    private double centerY;
    private double radiusX;
    private double radiusY;
    private Ellipse ellipse;

    /**
     * Costruttore della classe {@code EllipseShape}.
     *
     * @param centerX      coordinata X del centro dell'ellisse
     * @param centerY      coordinata Y del centro dell'ellisse
     * @param radiusX      raggio orizzontale dell'ellisse
     * @param radiusY      raggio verticale dell'ellisse
     * @param strokeColor  colore del contorno
     * @param fillColor    colore di riempimento
     */
    public EllipseShape(double centerX, double centerY, double radiusX, double radiusY, Color strokeColor, Color fillColor) {
        super(strokeColor, fillColor);
        this.centerX = centerX;
        this.centerY = centerY;
        this.radiusX = radiusX;
        this.radiusY = radiusY;
    }

    /**
     * Restituisce la coordinata X del centro.
     * @return la coordinata X del centro dell'ellisse
     */
    public double getCenterX() {
        return centerX;
    }

    /**
     * Imposta la coordinata X del centro.
     * @param centerX nuova coordinata X
     */
    public void setCenterX(double centerX) {
        this.centerX = centerX;
    }

    /**
     * Restituisce la coordinata Y del centro.
     * @return la coordinata Y del centro dell'ellisse
     */
    public double getCenterY() {
        return centerY;
    }

    /**
     * Imposta la coordinata Y del centro.
     * @param centerY nuova coordinata Y
     */
    public void setCenterY(double centerY) {
        this.centerY = centerY;
    }

    /**
     * Restituisce il raggio orizzontale dell'ellisse.
     * @return il raggio X
     */
    public double getRadiusX() {
        return radiusX;
    }

    /**
     * Imposta il raggio orizzontale dell'ellisse.
     * @param radiusX nuovo raggio X
     */
    public void setRadiusX(double radiusX) {
        this.radiusX = radiusX;
    }

    /**
     * Restituisce il raggio verticale dell'ellisse.
     * @return il raggio Y
     */
    public double getRadiusY() {
        return radiusY;
    }

    /**
     * Imposta il raggio verticale dell'ellisse.
     * @param radiusY nuovo raggio Y
     */
    public void setRadiusY(double radiusY) {
        this.radiusY = radiusY;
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
        map.put("centerX", getCenterX());
        map.put("centerY", getCenterY());
        map.put("radiusX", getRadiusX());
        map.put("radiusY", getRadiusY());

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
            ellipse = new Ellipse(centerX, centerY, radiusX, radiusY);
            this.ellipse.setStroke(getStrokeColor());
            this.ellipse.setFill(getFillColor());
        }
        return this.ellipse;
    }
}
