package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;

/**
 * Classe astratta che fornisce un'implementazione base per oggetti di tipo ShapeInterface.
 * <p>
 * Contiene le proprietà comuni a tutte le forme grafiche, come il colore del contorno (stroke)
 * e il colore di riempimento (fill), oltre ai metodi per accedervi, modificarli e aggiornare
 * il nodo grafico corrispondente. Le classi concrete devono implementare i metodi
 * {@code getNode()} e {@code updateNodePosition()}.
 */
public abstract class AbstractShape implements ShapeInterface {

    protected double x;
    protected double y;
    private Color strokeColor;
    private Color fillColor;

    /**
     * Costruttore base con posizione iniziale e colori.
     *
     * @param x           posizione X iniziale
     * @param y           posizione Y iniziale
     * @param strokeColor colore del bordo
     * @param fillColor   colore di riempimento
     */
    protected AbstractShape(double x, double y, Color strokeColor, Color fillColor) {
        this.x = x;
        this.y = y;
        this.strokeColor = strokeColor;
        this.fillColor = fillColor;
    }

    /**
     * Restituisce la coordinata X del punto di applicazione.
     *
     * @return valore X del punto di applicazione
     */
    public double getX() {
        return x;
    }

    /**
     * Imposta la coordinata X del punto di applicazione.
     *
     * @param x nuovo valore X del punto di applicazione
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Restituisce la coordinata Y del punto di applicazione.
     *
     * @return valore Y del punto di applicazione
     */
    public double getY() {
        return y;
    }

    /**
     * Imposta la coordinata Y del punto di applicazione.
     *
     * @param y nuovo valore Y del punto di applicazione
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * Sposta la forma di una quantità specificata lungo X e Y.
     *
     * @param dx spostamento lungo l'asse X
     * @param dy spostamento lungo l'asse Y
     */
    @Override
    public void move(double dx, double dy) {
        this.x += dx;
        this.y += dy;
        updateNodePosition();
    }

    /**
     * Imposta direttamente la posizione della forma.
     *
     * @param x nuova coordinata X
     * @param y nuova coordinata Y
     */
    @Override
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
        updateNodePosition();
    }

    /**
     * Restituisce il colore del contorno della forma.
     *
     * @return colore del bordo
     */
    public Color getStrokeColor() {
        return strokeColor;
    }

    /**
     * Imposta il colore del contorno della forma.
     * Aggiorna anche il nodo grafico, se già esistente.
     *
     * @param strokeColor nuovo colore del bordo
     */
    public void setStrokeColor(Color strokeColor) {
        this.strokeColor = strokeColor;
        refreshStyle();
    }

    /**
     * Restituisce il colore di riempimento della forma.
     *
     * @return colore di riempimento
     */
    public Color getFillColor() {
        return fillColor;
    }

    /**
     * Imposta il colore di riempimento della forma.
     * Aggiorna anche il nodo grafico, se già esistente.
     *
     * @param fillColor nuovo colore di riempimento
     */
    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        refreshStyle();
    }

    /**
     * Metodo chiamato automaticamente dopo ogni modifica al colore.
     * Le sottoclassi possono sovrascrivere questo metodo per aggiornare
     * il nodo grafico JavaFX (es. Rectangle, Ellipse, ecc.).
     */
    protected void refreshStyle() {
        // Intenzionalmente vuoto — da sovrascrivere nelle sottoclassi
    }

    /**
     * Restituisce il nodo JavaFX che rappresenta graficamente la forma.
     * Questo metodo deve essere implementato dalle sottoclassi.
     *
     * @return nodo JavaFX associato alla forma
     */
    @Override
    public abstract Node getNode();

    /**
     * Metodo da implementare nelle sottoclassi per aggiornare
     * la posizione del nodo grafico in base ai valori x e y.
     */
    protected abstract void updateNodePosition();
}
