package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;

/**
 * Interfaccia che rappresenta una forma grafica generica.
 * Ogni implementazione deve fornire un nodo JavaFX per la visualizzazione.
 */
public interface ShapeInterface {

    /**
     * Restituisce il nodo JavaFX associato alla forma.
     *
     * @return nodo grafico JavaFX della forma
     */
    Node getNode();

    // Posizionamento
    double getX();
    double getY();
    void move(double dx, double dy);
    void setPosition(double x, double y);

    // Stile
    void setStrokeColor(Color color);
    void setFillColor(Color color);
    Color getStrokeColor();
    Color getFillColor();
}

