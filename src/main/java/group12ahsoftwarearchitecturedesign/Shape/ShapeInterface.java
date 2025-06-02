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

    /**
     * Centra la forma alle coordinate specificate.
     *
     * @param centerX coordinata X del nuovo centro
     * @param centerY coordinata Y del nuovo centro
     */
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

    /**
     * Riflette verticalmente la forma rispetto al suo asse orizzontale.
     */
    void flipVertical();

    /**
     * Riflette orizzontalmente la forma rispetto al suo asse verticale.
     */
    void flipHorizontal();

    /**
     * Restituisce il fattore di scala lungo l'asse X.
     *
     * @return scala lungo l'asse X
     */
    double getScaleX();

    /**
     * Imposta il fattore di scala lungo l'asse X.
     *
     * @param scaleX nuovo valore di scala lungo l'asse X
     */
    void setScaleX(double scaleX);

    /**
     * Restituisce il fattore di scala lungo l'asse Y.
     *
     * @return scala lungo l'asse Y
     */
    double getScaleY();

    /**
     * Imposta il fattore di scala lungo l'asse Y.
     *
     * @param scaleY nuovo valore di scala lungo l'asse Y
     */
    void setScaleY(double scaleY);
}
