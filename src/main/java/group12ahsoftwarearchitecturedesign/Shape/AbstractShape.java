package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;

/**
 * Classe astratta che fornisce un'implementazione base per oggetti di tipo ShapeInterface.
 * <p>
 * Contiene le proprietà comuni a tutte le forme grafiche, come il colore del contorno (stroke)
 * e il colore di riempimento (fill), oltre ai metodi per accedervi e modificarli.
 * Le classi concrete devono implementare il metodo getNode(), che restituisce
 * il nodo grafico JavaFX associato alla forma.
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
     * Restituisce la coordinata X del punto iniziale.
     *
     * @return Valore X del punto iniziale.
     */
    public double getX() {
        return x;
    }

    /**
     * Imposta la coordinata X del punto iniziale.
     *
     * @param x Nuovo valore X del punto iniziale.
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Restituisce la coordinata Y del punto iniziale.
     *
     * @return Valore Y del punto iniziale.
     */
    public double getY() {
        return y;
    }

    /**
     * Imposta la coordinata Y del punto iniziale.
     *
     * @param y Nuovo valore X del punto iniziale.
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * Sposta la forma di un offset specificato.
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
     * Imposta una nuova posizione assoluta per la forma.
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
     * Restituisce il colore del contorno.
     *
     * @return il colore del contorno
     */
    public Color getStrokeColor() {
        return strokeColor;
    }

    /**
     * Imposta il colore del contorno.
     *
     * @param strokeColor il nuovo colore del contorno
     */
    public void setStrokeColor(Color strokeColor) {
        this.strokeColor = strokeColor;
    }

    /**
     * Restituisce il colore di riempimento.
     *
     * @return il colore di riempimento
     */
    public Color getFillColor() {
        return fillColor;
    }

    /**
     * Imposta il colore di riempimento.
     *
     * @param fillColor il nuovo colore di riempimento
     */
    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
    }

    /**
     * Capovolge la forma verticalmente modificando il suo fattore di scala sull'asse Y.
     * Un fattore di scala negativo rispetto all'attuale produce l'effetto di un flip verticale.
     */
    @Override
    public void flipVertical() {
        setScaleY(-getScaleY());
    }

    /**
     * Capovolge la forma orizzontalmente modificando il suo fattore di scala sull'asse X.
     * Un fattore di scala negativo rispetto all'attuale produce l'effetto di un flip orizzontale.
     */
    @Override
    public void flipHorizontal() {
        setScaleX(-getScaleX());
    }

    /**
     * Restituisce il nodo JavaFX che rappresenta graficamente la forma.
     * Questo metodo deve essere implementato dalle sottoclassi.
     *
     * @return il nodo JavaFX associato alla forma
     */
    @Override
    public abstract Node getNode();

    /**
     * Metodo astratto che aggiorna la posizione del nodo grafico associato alla forma.
     * Deve essere implementato dalle sottoclassi per riflettere visivamente le modifiche
     * alle coordinate (x, y).
     */
    protected abstract void updateNodePosition();

    /**
     * Restituisce l'angolo di rotazione corrente del nodo grafico associato.
     *
     * @return angolo di rotazione in gradi
     */
    @Override
    public double getRotation() {
        return getNode().getRotate();
    }

    /**
     * Imposta l'angolo di rotazione del nodo grafico associato.
     *
     * @param angle angolo di rotazione in gradi
     */
    @Override
    public void setRotation(double angle) {
        Node node = getNode();
        node.setRotate(angle);
    }

    /**
     * Restituisce il fattore di scala lungo l'asse X del nodo grafico.
     *
     * @return valore di scala lungo X
     */
    @Override
    public double getScaleX() {
        return getNode().getScaleX();
    }

    /**
     * Imposta il fattore di scala lungo l'asse X del nodo grafico.
     *
     * @param scaleX nuovo valore di scala lungo X
     */
    @Override
    public void setScaleX(double scaleX) {
        getNode().setScaleX(scaleX);
    }

    /**
     * Restituisce il fattore di scala lungo l'asse Y del nodo grafico.
     *
     * @return valore di scala lungo Y
     */
    @Override
    public double getScaleY() {
        return getNode().getScaleY();
    }

    /**
     * Imposta il fattore di scala lungo l'asse Y del nodo grafico.
     *
     * @param scaleY nuovo valore di scala lungo Y
     */
    @Override
    public void setScaleY(double scaleY) {
        getNode().setScaleY(scaleY);
    }


}
