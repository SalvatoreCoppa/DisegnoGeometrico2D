package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.HashMap;
import java.util.Map;

/**
 * Rappresenta un rettangolo come implementazione concreta di AbstractShape.
 * Contiene le coordinate della posizione, larghezza e altezza, oltre ai colori
 * di contorno e riempimento. Fornisce anche un nodo JavaFX per la visualizzazione
 * e una mappa serializzabile per l'esportazione.
 */
public class RectShape extends AbstractShape implements SerializableShape {
    private double width;
    private double height;
    private Rectangle rect;

    /**
     * Costruisce un nuovo oggetto RectShape con i parametri specificati.
     *
     * @param x           coordinata X dell'angolo superiore sinistro
     * @param y           coordinata Y dell'angolo superiore sinistro
     * @param width       larghezza del rettangolo
     * @param height      altezza del rettangolo
     * @param strokeColor colore del contorno
     * @param fillColor   colore di riempimento
     */
    public RectShape(double x, double y, double width, double height, Color strokeColor, Color fillColor) {
        super(x, y, strokeColor, fillColor);
        this.width = width;
        this.height = height;
    }

    /**
     * Restituisce la larghezza del rettangolo.
     *
     * @return Valore della larghezza del rettangolo.
     */
    public double getWidth() {
        return width;
    }

    /**
     * Imposta la larghezza del rettangolo.
     *
     * @param width Nuovo valore della larghezza del rettangolo.
     */
    public void setWidth(double width) {
        this.width = width;
    }

    /**
     * Restituisce l'altezza del rettangolo.
     *
     * @return Valore dell'altezza del rettangolo.
     */
    public double getHeight() {
        return height;
    }

    /**
     * Imposta l'altezza del rettangolo.
     *
     * @param height Nuovo valore dell'altezza del rettangolo.
     */
    public void setHeight(double height) {
        this.height = height;
    }

    /**
     * Imposta la coordinata X dell'angolo superiore sinistro del rettangolo.
     *
     * @param x nuova coordinata X
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Imposta la coordinata Y dell'angolo superiore sinistro del rettangolo.
     *
     * @param y nuova coordinata Y
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * Restituisce il nodo JavaFX corrispondente al rettangolo.
     * Il nodo viene creato una sola volta e riutilizzato per migliorare le prestazioni.
     *
     * @return nodo Rectangle configurato con le proprietà della forma
     */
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

    /**
     * Restituisce una rappresentazione serializzabile della forma sotto forma di mappa.
     * Include tipo, dimensioni e colori.
     *
     * @return mappa contenente i dati della forma rettangolare
     */
    public Map<String, Object> toSerializableMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("type", "Rectangle");
        map.put("X", getX());
        map.put("Y", getY());
        map.put("width", getWidth());
        map.put("height", getHeight());
        map.put("strokeColor", getStrokeColor().toString());
        map.put("fillColor", getFillColor().toString());
        map.put("rotation", getNode().getRotate());
        map.put("scaleX", getNode().getScaleX());
        map.put("scaleY", getNode().getScaleY());

        return map;
    }

    /**
     * Aggiorna la posizione e le dimensioni del nodo grafico {@code Rectangle}
     * in base ai valori correnti di {@code x}, {@code y}, {@code width} e {@code height}.
     */
    public void updateNodePosition() {
        if (rect != null) {
            rect.setX(x);
            rect.setY(y);
            rect.setWidth(width);
            rect.setHeight(height);
        }
    }

    /**
     * Crea e restituisce una copia indipendente di questa forma rettangolare.
     *
     * @return una nuova istanza di RectShape con le stesse proprietà
     */
    @Override
    public ShapeInterface duplicate() {
        RectShape copy = new RectShape(
                this.x,
                this.y,
                this.getWidth(),
                this.getHeight(),
                this.getStrokeColor(),
                this.getFillColor()
        );
        copy.setRotation(this.getRotation());
        copy.setScaleX(this.getScaleX());
        copy.setScaleY(this.getScaleY());

        return copy;
    }

    /**
     * Centra il rettangolo rispetto al punto specificato.
     *
     * @param centerX coordinata X del centro desiderato
     * @param centerY coordinata Y del centro desiderato
     */
    @Override
    public void centerAt(double centerX, double centerY) {
        double newX = centerX - getWidth() / 2.0;
        double newY = centerY - getHeight() / 2.0;
        setPosition(newX, newY);
    }
}
