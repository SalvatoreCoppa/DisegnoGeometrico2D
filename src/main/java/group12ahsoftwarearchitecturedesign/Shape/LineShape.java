package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

import java.util.HashMap;
import java.util.Map;

/**
 * Rappresenta una linea come implementazione concreta di {@link AbstractShape}.
 * Incapsula le coordinate e il colore del tratto della linea.
 */
public class LineShape extends AbstractShape implements ShapeInterface,SerializableShape{
    private double x1;
    private double y1;
    private double x2;
    private double y2;
    private Line line;

    /**
     * Costruisce una nuova {@code LineShape} con le coordinate e il colore del bordo specificati.
     *
     * @param x1          Coordinata X del punto iniziale.
     * @param y1          Coordinata Y del punto iniziale.
     * @param x2          Coordinata X del punto finale.
     * @param y2          Coordinata Y del punto finale.
     * @param strokeColor Colore del bordo della linea.
     */
    public LineShape(double x1, double y1, double x2, double y2, Color strokeColor) {
        super(strokeColor, null);
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    /**
     * Restituisce la coordinata X del punto iniziale.
     *
     * @return Valore X del punto iniziale.
     */
    public double getX1() {
        return x1;
    }

    /**
     * Imposta la coordinata X del punto iniziale.
     *
     * @param x1 Nuovo valore X del punto iniziale.
     */
    public void setX1(double x1) {
        this.x1 = x1;
    }

    /**
     * Restituisce la coordinata Y del punto iniziale.
     *
     * @return Valore Y del punto iniziale.
     */
    public double getY1() {
        return y1;
    }

    /**
     * Imposta la coordinata Y del punto iniziale.
     *
     * @param y1 Nuovo valore Y del punto iniziale.
     */
    public void setY1(double y1) {
        this.y1 = y1;
    }

    /**
     * Restituisce la coordinata X del punto finale.
     *
     * @return Valore X del punto finale.
     */
    public double getX2() {
        return x2;
    }

    /**
     * Imposta la coordinata X del punto finale.
     *
     * @param x2 Nuovo valore X del punto finale.
     */
    public void setX2(double x2) {
        this.x2 = x2;
    }

    /**
     * Restituisce la coordinata Y del punto finale.
     *
     * @return Valore Y del punto finale.
     */
    public double getY2() {
        return y2;
    }

    /**
     * Imposta la coordinata Y del punto finale.
     *
     * @param y2 Nuovo valore Y del punto finale.
     */
    public void setY2(double y2) {
        this.y2 = y2;
    }

    /**
     * Restituisce il nodo JavaFX corrispondente alla linea.
     * Il nodo viene creato una sola volta e poi riutilizzato per migliorarne l'efficienza.
     *
     * @return il nodo JavaFX rappresentante la linea
     */
    @Override
    public Node getNode() {
        if (line == null) {
            line = new Line(x1, y1, x2, y2);
            line.setStroke(getStrokeColor());
        }
        return this.line;
    }

    /**
     * Restituisce una rappresentazione serializzabile della forma come mappa di proprietà.
     * Utile per il salvataggio o esportazione in formati strutturati (es. JSON).
     *
     * @return mappa contenente le proprietà della linea
     */
    public Map<String, Object> toSerializableMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("type", "Line");
        map.put("X1", getX1());
        map.put("X2", getX2());
        map.put("Y1", getY1());
        map.put("Y2", getY2());
        if (getStrokeColor() != null) {
            map.put("strokeColor", getStrokeColor().toString());
        } else {
            map.put("strokeColor", "none");
        }
        return map;
    }

}
