package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementazione concreta di una forma poligonale.
 *
 * <p>Estende {@link AbstractShape} e implementa {@link SerializableShape}.
 * Rappresenta un poligono definito da una lista di coordinate (x, y) dei suoi vertici.
 * Gestisce la grafica tramite un nodo JavaFX {@link Polygon}.</p>
 *
 * <p>Fornisce metodi per centrare il poligono in una posizione specifica,
 * spostarlo, scalarlo, duplicarlo, e serializzarne lo stato.</p>
 *
 * @see AbstractShape
 * @see SerializableShape
 */
public class PolygonShape extends AbstractShape implements SerializableShape {

    /**
     * Nodo JavaFX Polygon utilizzato per la visualizzazione
     */
    private final Polygon polygon;
    /**
     * Lista di coordinate (x, y) che definiscono i vertici del poligono
     */
    private List<Double> points;

    /**
     * Costruisce un nuovo poligono con i punti specificati e i colori di bordo e riempimento.
     *
     * @param points      lista di coordinate doppie (x, y) dei vertici del poligono
     * @param strokeColor colore del bordo
     * @param fillColor   colore di riempimento
     */
    public PolygonShape(List<Double> points, Color strokeColor, Color fillColor) {
        super(0, 0, strokeColor, fillColor);
        this.points = new ArrayList<>(points);
        this.polygon = new Polygon();
        this.polygon.getPoints().addAll(this.points);
        this.polygon.setStroke(strokeColor);
        this.polygon.setFill(fillColor);
        updateCenter();
    }

    /**
     * Calcola e aggiorna il centroide del poligono basandosi sui punti attuali.
     * Il centroide viene salvato nelle proprietà {@code x} e {@code y}.
     */
    private void updateCenter() {
        double sumX = 0;
        double sumY = 0;
        for (int i = 0; i < points.size(); i += 2) {
            sumX += points.get(i);
            sumY += points.get(i + 1);
        }
        int numPoints = points.size() / 2;
        this.x = sumX / numPoints;
        this.y = sumY / numPoints;
    }

    /**
     * Sposta il poligono in modo che il suo centroide sia posizionato
     * alle coordinate specificate.
     *
     * @param centerX coordinata X del nuovo centro
     * @param centerY coordinata Y del nuovo centro
     */
    @Override
    public void centerAt(double centerX, double centerY) {
        double dx = centerX - this.x;
        double dy = centerY - this.y;

        for (int i = 0; i < points.size(); i += 2) {
            points.set(i, points.get(i) + dx);         // aggiorna X
            points.set(i + 1, points.get(i + 1) + dy); // aggiorna Y
        }

        polygon.getPoints().setAll(points); // aggiorna nodo grafico
        this.x = centerX;
        this.y = centerY;
    }

    /**
     * Imposta una nuova posizione per il centroide del poligono.
     *
     * @param x nuova coordinata X del centro
     * @param y nuova coordinata Y del centro
     */
    @Override
    public void setPosition(double x, double y) {
        centerAt(x, y);
    }

    /**
     * Aggiorna la posizione del nodo grafico in base ai punti attuali
     * e ricalcola il centroide.
     */
    @Override
    protected void updateNodePosition() {
        polygon.getPoints().setAll(points);
        updateCenter();
    }

    /**
     * Restituisce il nodo grafico JavaFX che rappresenta questo poligono.
     *
     * @return il nodo {@link Polygon} associato alla forma
     */
    @Override
    public Node getNode() {
        return polygon;
    }

    /**
     * Crea una copia profonda della forma poligonale corrente,
     * mantenendo colori, punti e trasformazioni.
     *
     * @return una nuova istanza di {@code PolygonShape} con gli stessi dati
     */
    @Override
    public ShapeInterface duplicate() {
        PolygonShape copy = new PolygonShape(points, getStrokeColor(), getFillColor());
        copy.setRotation(this.getRotation());
        copy.setScaleX(this.getScaleX());
        copy.setScaleY(this.getScaleY());
        return copy;
    }

    /**
     * Converte la forma in una rappresentazione serializzabile sotto forma di mappa.
     * La mappa contiene tipo, lista punti, colore bordo, colore riempimento,
     * rotazione e fattori di scala.
     *
     * @return mappa con le proprietà serializzabili della forma
     */
    @Override
    public Map<String, Object> toSerializableMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("type", "Polygon");
        map.put("points", new ArrayList<>(points));
        map.put("strokeColor", getStrokeColor() != null ? getStrokeColor().toString() : "none");
        map.put("fillColor", getFillColor() != null ? getFillColor().toString() : "none");
        map.put("rotation", getNode().getRotate());
        map.put("scaleX", getNode().getScaleX());
        map.put("scaleY", getNode().getScaleY());
        return map;
    }

    /**
     * Sposta il poligono applicando un offset orizzontale e verticale a tutti i suoi punti.
     *
     * @param dx spostamento orizzontale
     * @param dy spostamento verticale
     */
    @Override
    public void move(double dx, double dy) {
        for (int i = 0; i < points.size(); i += 2) {
            points.set(i, points.get(i) + dx);
            points.set(i + 1, points.get(i + 1) + dy);
        }

        polygon.getPoints().setAll(points);
        updateCenter();
    }

    /**
     * Restituisce una copia dei punti attuali del poligono.
     *
     * @return lista dei punti (coordinate x, y)
     */
    public List<Double> getPoints() {
        return new ArrayList<>(points);
    }

    /**
     * Imposta nuovi punti per il poligono e aggiorna la visualizzazione e il centro.
     *
     * @param newPoints lista di nuovi punti (coordinate x, y)
     */
    public void setPoints(List<Double> newPoints) {
        this.points = new ArrayList<>(newPoints);
        polygon.getPoints().setAll(this.points);
        updateCenter();
    }

    /**
     * Ridimensiona il poligono rispetto al proprio centroide.
     *
     * @param scaleX fattore di scala orizzontale
     * @param scaleY fattore di scala verticale
     */
    public void scale(double scaleX, double scaleY) {
        double centerX = this.x;
        double centerY = this.y;

        for (int i = 0; i < points.size(); i += 2) {
            double x = points.get(i);
            double y = points.get(i + 1);

            double newX = centerX + (x - centerX) * scaleX;
            double newY = centerY + (y - centerY) * scaleY;

            points.set(i, newX);
            points.set(i + 1, newY);
        }

        polygon.getPoints().setAll(points);
        updateCenter();
    }
}
