package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

import java.util.HashMap;
import java.util.Map;

/**
 * La classe {@code LineShape} rappresenta una linea come implementazione concreta di {@link AbstractShape}.
 * Incapsula le coordinate iniziali e finali, e gestisce il colore del bordo.
 * Fornisce metodi per la serializzazione e per ottenere il nodo grafico JavaFX.
 */
public class LineShape extends AbstractShape implements SerializableShape {

    private double x2;
    private double y2;
    private Line line;

    /**
     * Costruisce una nuova {@code LineShape} con coordinate e colore specificati.
     *
     * @param x1          coordinata X del punto iniziale
     * @param y1          coordinata Y del punto iniziale
     * @param x2          coordinata X del punto finale
     * @param y2          coordinata Y del punto finale
     * @param strokeColor colore del bordo
     */
    public LineShape(double x1, double y1, double x2, double y2, Color strokeColor) {
        super(x1, y1, strokeColor, null); // le linee non hanno fill
        this.x2 = x2;
        this.y2 = y2;
    }

    public double getX2() {
        return x2;
    }

    public void setX2(double x2) {
        this.x2 = x2;
    }

    public double getY2() {
        return y2;
    }

    public void setY2(double y2) {
        this.y2 = y2;
    }

    /**
     * Restituisce il nodo JavaFX corrispondente alla linea.
     * Il nodo viene creato una sola volta e riutilizzato.
     *
     * @return nodo JavaFX {@code Line}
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
     * Aggiorna la posizione del nodo JavaFX in base alle coordinate della linea.
     */
    @Override
    protected void updateNodePosition() {
        if (line != null) {
            line.setStartX(x);
            line.setStartY(y);
            line.setEndX(x2);
            line.setEndY(y2);
        }
    }

    /**
     * Aggiorna il colore del bordo del nodo grafico JavaFX.
     * Questo metodo viene richiamato automaticamente ogni volta che il colore viene modificato.
     */
    @Override
    protected void refreshStyle() {
        if (line != null) {
            line.setStroke(getStrokeColor());
        }
    }

    /**
     * Restituisce una mappa con i dati serializzabili della linea.
     *
     * @return mappa contenente tipo, coordinate e colore del bordo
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
        return map;
    }
}
