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
public class LineShape extends AbstractShape implements SerializableShape {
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
        super(x1, y1, strokeColor, null);
        this.x2 = x2;
        this.y2 = y2;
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
            line = new Line();
            line.setStroke(getStrokeColor());
        }
        updateNodePosition();
        return line;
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
        map.put("X1", getX());
        map.put("X2", getX2());
        map.put("Y1", getY());
        map.put("Y2", getY2());
        if (getStrokeColor() != null) {
            map.put("strokeColor", getStrokeColor().toString());
        } else {
            map.put("strokeColor", "none");
        }
        return map;
    }

    /**
     * Aggiorna la posizione del nodo grafico {@code Line}
     * in base alle coordinate correnti della linea.
     */
    @Override
    public void updateNodePosition() {
        if (line != null) {
            line.setStartX(x);
            line.setStartY(y);
            line.setEndX(x2);
            line.setEndY(y2);
        }
    }

    /**
     * Sposta la linea di un offset specificato (entrambi i punti).
     *
     * @param dx spostamento lungo l'asse X
     * @param dy spostamento lungo l'asse Y
     */
    @Override
    public void move(double dx, double dy) {
        this.x += dx;
        this.y += dy;
        this.x2 += dx;
        this.y2 += dy;
        updateNodePosition();
    }

    /**
     * Imposta una nuova posizione assoluta per la linea.
     *
     * @param x nuova coordinata X punto iniziale
     * @param y nuova coordinata Y punto iniziale
     */
    @Override
    public void setPosition(double x, double y) {
        double dx = x - this.x;
        double dy = y - this.y;

        this.x = x;
        this.y = y;
        this.x2 += dx;
        this.y2 += dy;

        updateNodePosition();
    }

    @Override
    public ShapeInterface duplicate() {
        return new LineShape(
                this.x,
                this.y,
                this.x2,
                this.y2,
                this.getStrokeColor()
        );
    }

    @Override
    public void centerAt(double centerX, double centerY) {
        double newX = centerX - (x2 - x) / 2.0;
        double newY = centerY - (y2 - y) / 2.0;
        setPosition(newX, newY);
    }
}
