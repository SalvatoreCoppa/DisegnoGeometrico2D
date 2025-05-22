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
    private Color strokeColor;
    private Color fillColor;

    /**
     * Costruttore protetto che inizializza i colori della forma.
     *
     * @param strokeColor colore del contorno
     * @param fillColor   colore di riempimento
     */
    protected AbstractShape(Color strokeColor, Color fillColor) {
        this.strokeColor = strokeColor;
        this.fillColor = fillColor;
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
     * Restituisce il nodo JavaFX che rappresenta graficamente la forma.
     * Questo metodo deve essere implementato dalle sottoclassi.
     *
     * @return il nodo JavaFX associato alla forma
     */
    @Override
    public abstract Node getNode();
}
