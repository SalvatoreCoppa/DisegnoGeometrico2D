package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;

import java.util.HashMap;
import java.util.Map;

/**
 * La classe {@code EllipseShape} rappresenta una forma geometrica di tipo ellisse.
 * Estende {@code AbstractShape} e implementa l'interfaccia {@code SerializableShape}.
 * Fornisce metodi per la gestione delle proprietà geometriche, la serializzazione
 * e la generazione del nodo grafico JavaFX.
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

    public double getRadiusX() {
        return radiusX;
    }

    public void setRadiusX(double radiusX) {
        this.radiusX = radiusX;
    }

    public double getRadiusY() {
        return radiusY;
    }

    public void setRadiusY(double radiusY) {
        this.radiusY = radiusY;
    }

    @Override
    public Node getNode() {
        if (ellipse == null) {
            ellipse = new Ellipse(x, y, radiusX, radiusY);
            ellipse.setStroke(getStrokeColor());
            ellipse.setFill(getFillColor());
        }
        return ellipse;
    }

    @Override
    public void updateNodePosition() {
        if (ellipse != null) {
            ellipse.setCenterX(x);
            ellipse.setCenterY(y);
            ellipse.setRadiusX(radiusX);
            ellipse.setRadiusY(radiusY);
        }
    }

    /**
     * Aggiorna i colori del nodo JavaFX (fill e stroke).
     * Questo metodo viene invocato automaticamente quando si modificano i colori della forma.
     */
    @Override
    protected void refreshStyle() {
        if (ellipse != null) {
            ellipse.setFill(getFillColor());
            ellipse.setStroke(getStrokeColor());
        }
    }

    @Override
    public Map<String, Object> toSerializableMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("type", "Ellipse");
        map.put("centerX", getX());
        map.put("centerY", getY());
        map.put("radiusX", getRadiusX());
        map.put("radiusY", getRadiusY());
        map.put("strokeColor", getStrokeColor() != null ? getStrokeColor().toString() : "none");
        map.put("fillColor", getFillColor() != null ? getFillColor().toString() : "none");
        return map;
    }
}
