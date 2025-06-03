package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Shape.EllipseShape;
import group12ahsoftwarearchitecturedesign.Shape.LineShape;
import group12ahsoftwarearchitecturedesign.Shape.RectShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Modello che rappresenta l'insieme delle forme disegnate.
 * Utilizza una lista osservabile per permettere l'aggiornamento automatico della vista
 * in caso di modifiche (aggiunta o rimozione di forme).
 */
public class DrawingModel {

    /**
     * Lista osservabile contenente tutte le forme disegnate.
     */
    private final ObservableList<ShapeInterface> shapes;

    /**
     * Costruttore che inizializza la lista delle forme come lista osservabile.
     */
    public DrawingModel() {
        this.shapes = FXCollections.observableArrayList();
    }

    /**
     * Aggiunge una nuova forma alla lista.
     *
     * @param shape la forma da aggiungere
     */
    public void addShape(ShapeInterface shape) {
        shapes.add(shape);
    }

    /**
     * Rimuove una nuova forma alla lista.
     *
     * @param shape la forma da rimuovere
     */
    public void removeShape(ShapeInterface shape) {
        shapes.remove(shape);
    }


    /**
     * Restituisce la lista osservabile delle forme disegnate.
     *
     * @return la lista osservabile delle forme
     */
    public ObservableList<ShapeInterface> getShapes() {
        return shapes;
    }


    /**
     * Sposta una forma all'indice specificato nella lista delle forme.
     *
     * @param shape la forma da spostare
     * @param index la posizione di destinazione nella lista
     */

    public void moveToIndex(ShapeInterface shape, int index) {
        if (!shapes.contains(shape) || index < 0 || index > shapes.size()) return;
        shapes.remove(shape);
        shapes.add(index, shape);
    }

    /**
     * Porta la forma specificata in primo piano, ovvero la sposta alla fine della lista delle forme.
     *
     * @param shape la forma da portare in primo piano
     */
    public void bringToFront(ShapeInterface shape) {
        if (shapes.remove(shape)) {
            shapes.add(shape);
        }
    }

    /**
     * Porta la forma specificata in sul fondo dello schermo, ovvero la sposta all'inizio della lista delle forme.
     *
     * @param shapeBringToBack la forma da portare in primo piano
     */
    public void bringToBack(ShapeInterface shapeBringToBack) {
        if (shapes.remove(shapeBringToBack)) {
            shapes.add(0, shapeBringToBack);
        }
    }

}
