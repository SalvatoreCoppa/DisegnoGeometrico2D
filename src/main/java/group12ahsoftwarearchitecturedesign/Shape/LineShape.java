package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

import java.util.HashMap;
import java.util.Map;

/**
 * Rappresenta una linea come implementazione concreta di {@link AbstractShape}.
 * La linea è definita da due punti (iniziale e finale) e può essere visualizzata
 * tramite un nodo JavaFX. Supporta trasformazioni grafiche come rotazione e scala.
 */
public class LineShape extends AbstractShape implements SerializableShape {
    private double x2;
    private double y2;
    private Line line;

    /**
     * Costruisce una nuova {@code LineShape} con coordinate iniziali e finali
     * e un colore per il bordo.
     *
     * @param x1          coordinata X del punto iniziale della linea
     * @param y1          coordinata Y del punto iniziale della linea
     * @param x2          coordinata X del punto finale della linea
     * @param y2          coordinata Y del punto finale della linea
     * @param strokeColor colore del bordo della linea
     */
    public LineShape(double x1, double y1, double x2, double y2, Color strokeColor) {
        super(x1, y1, strokeColor, null);
        this.x2 = x2;
        this.y2 = y2;
    }

    /**
     * Restituisce la coordinata X del punto finale della linea.
     *
     * @return valore X finale
     */
    public double getX2() {
        return x2;
    }

    /**
     * Imposta la coordinata X del punto finale della linea.
     *
     * @param x2 nuova coordinata X finale
     */
    public void setX2(double x2) {
        this.x2 = x2;
    }

    /**
     * Restituisce la coordinata Y del punto finale della linea.
     *
     * @return valore Y finale
     */
    public double getY2() {
        return y2;
    }

    /**
     * Imposta la coordinata Y del punto finale della linea.
     *
     * @param y2 nuova coordinata Y finale
     */
    public void setY2(double y2) {
        this.y2 = y2;
    }

    /**
     * Restituisce il nodo JavaFX rappresentante la linea.
     * Se non esiste, viene creato e aggiornato con le coordinate correnti.
     *
     * @return nodo grafico JavaFX (oggetto {@link Line})
     */
    @Override
    public Node getNode() {
        if (line == null) {
            line = new Line();
        }
        line.setStroke(getStrokeColor());
        updateNodePosition();
        return line;
    }

    /**
     * Aggiorna le coordinate del nodo grafico della linea in base ai valori correnti
     * di inizio e fine (x, y, x2, y2).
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
     * Sposta la linea di un certo offset in X e Y.
     *
     * @param dx spostamento orizzontale
     * @param dy spostamento verticale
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
     * Imposta una nuova posizione assoluta per il punto iniziale della linea.
     * Il punto finale viene spostato mantenendo la stessa distanza relativa.
     *
     * @param x nuova coordinata X del punto iniziale
     * @param y nuova coordinata Y del punto iniziale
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

    /**
     * Crea e restituisce una copia indipendente della linea, con tutte le proprietà
     * grafiche mantenute (posizione, colori, rotazione, scala).
     *
     * @return nuova istanza di {@code LineShape} duplicata
     */
    @Override
    public ShapeInterface duplicate() {
        LineShape copy = new LineShape(
                this.x,
                this.y,
                this.x2,
                this.y2,
                this.getStrokeColor()
        );
        copy.setRotation(this.getRotation());
        copy.setScaleX(this.getScaleX());
        copy.setScaleY(this.getScaleY());

        return copy;
    }

    /**
     * Centra la linea attorno a un punto dato, mantenendo la sua lunghezza e orientamento.
     *
     * @param centerX coordinata X del nuovo centro
     * @param centerY coordinata Y del nuovo centro
     */
    @Override
    public void centerAt(double centerX, double centerY) {
        double newX = centerX - (x2 - x) / 2.0;
        double newY = centerY - (y2 - y) / 2.0;
        setPosition(newX, newY);
    }

    /**
     * Restituisce una mappa contenente tutte le proprietà serializzabili della linea,
     * utile per salvataggi su file o esportazioni.
     *
     * @return mappa con tipo, coordinate, colore, rotazione e scala della linea
     */
    @Override
    public Map<String, Object> toSerializableMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("type", "Line");
        map.put("X1", getX());
        map.put("Y1", getY());
        map.put("X2", getX2());
        map.put("Y2", getY2());
        map.put("strokeColor", getStrokeColor() != null ? getStrokeColor().toString() : "none");
        map.put("fillColor", "none"); // Coerenza con altre forme
        map.put("rotation", getNode().getRotate());
        map.put("scaleX", getNode().getScaleX());
        map.put("scaleY", getNode().getScaleY());

        return map;
    }
}
