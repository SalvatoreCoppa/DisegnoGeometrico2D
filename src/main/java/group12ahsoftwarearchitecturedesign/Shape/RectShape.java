package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.HashMap;
import java.util.Map;

/**
 * Rappresenta un rettangolo come implementazione concreta di {@link AbstractShape}.
 * Contiene le coordinate della posizione, larghezza e altezza, oltre ai colori
 * di contorno e riempimento. Fornisce anche un nodo JavaFX per la visualizzazione
 * e una mappa serializzabile per l'esportazione.
 */
public class RectShape extends AbstractShape implements SerializableShape {

    private double width;
    private double height;
    private Rectangle rect;

    /**
     * Costruisce un nuovo oggetto {@code RectShape} con i parametri specificati.
     *
     * @param x           coordinata X dell'angolo superiore sinistro
     * @param y           coordinata Y dell'angolo superiore sinistro
     * @param width       larghezza del rettangolo
     * @param height      altezza del rettangolo
     * @param strokeColor colore del bordo
     * @param fillColor   colore di riempimento
     */
    public RectShape(double x, double y, double width, double height, Color strokeColor, Color fillColor) {
        super(x, y, strokeColor, fillColor);
        this.width = width;
        this.height = height;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    @Override
    public Node getNode() {
        if (rect == null) {
            rect = new Rectangle();
            rect.setStroke(getStrokeColor());
            rect.setFill(getFillColor());
        }
        updateNodePosition();
        return rect;
    }

    @Override
    public void updateNodePosition() {
        if (rect != null) {
            rect.setX(x);
            rect.setY(y);
            rect.setWidth(width);
            rect.setHeight(height);
        }
    }

    /**
     * Aggiorna i colori del nodo JavaFX (fill e stroke).
     * Questo metodo viene invocato automaticamente quando si modificano i colori della forma.
     */
    @Override
    protected void refreshStyle() {
        if (rect != null) {
            rect.setFill(getFillColor());
            rect.setStroke(getStrokeColor());
        }
    }

    @Override
    public Map<String, Object> toSerializableMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("type", "Rectangle");
        map.put("X", getX());
        map.put("Y", getY());
        map.put("width", getWidth());
        map.put("height", getHeight());
        map.put("strokeColor", getStrokeColor().toString());
        map.put("fillColor", getFillColor().toString());
        return map;
    }
}
