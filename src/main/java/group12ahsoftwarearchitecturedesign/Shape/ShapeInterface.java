package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;

/**
 * Interfaccia che rappresenta una forma grafica generica.
 * Ogni implementazione deve fornire un nodo JavaFX per la visualizzazione
 * e metodi per gestire posizione e stile grafico.
 */
public interface ShapeInterface {

    /**
     * Restituisce il nodo JavaFX associato alla forma.
     *
     * @return nodo grafico JavaFX della forma
     */
    Node getNode();

    /**
     * Crea e restituisce una copia indipendente della forma.
     * La nuova istanza ha lo stesso aspetto e proprietà della forma originale.
     *
     * @return una nuova forma duplicata
     */
    ShapeInterface duplicate();



    /**
     * Restituisce la coordinata X della posizione della forma.
     *
     * @return coordinata X
     */
    double getX();

    /**
     * Restituisce la coordinata Y della posizione della forma.
     *
     * @return coordinata Y
     */
    double getY();

    /**
     * Muove la forma di un certo offset orizzontale e verticale.
     *
     * @param dx spostamento lungo l'asse X
     * @param dy spostamento lungo l'asse Y
     */
    void move(double dx, double dy);

    /**
     * Imposta una nuova posizione assoluta per la forma.
     *
     * @param x nuova coordinata X
     * @param y nuova coordinata Y
     */
    void setPosition(double x, double y);

    /**
     * Restituisce il colore del bordo della forma.
     *
     * @return colore del bordo
     */
    Color getStrokeColor();

    /**
     * Imposta il colore del bordo della forma.
     *
     * @param color nuovo colore del bordo
     */
    void setStrokeColor(Color color);

    /**
     * Restituisce il colore di riempimento della forma.
     *
     * @return colore di riempimento
     */
    Color getFillColor();

    /**
     * Imposta il colore di riempimento della forma.
     *
     * @param color nuovo colore di riempimento
     */
    void setFillColor(Color color);

    void centerAt(double centerX, double centerY);

    /**
     * Restituisce l'angolo di rotazione della forma (in gradi).
     *
     * @return angolo di rotazione
     */
    double getRotation();

    /**
     * Imposta l'angolo di rotazione della forma (in gradi).
     *
     * @param angle nuovo angolo di rotazione
     */
    void setRotation(double angle);

    void flipVertical();
    void flipHorizontal();

    double getScaleX();
    double getScaleY();
    void setScaleX(double scaleX);
    void setScaleY(double scaleY);


}

