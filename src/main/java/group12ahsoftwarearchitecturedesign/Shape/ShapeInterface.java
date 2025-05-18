package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;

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
}

