package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.paint.Color;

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
     * Rimuove tutte le forme dalla lista, svuotando il disegno.
     */
    public void clear() {
        shapes.clear();
    }

    public void moveShape(ShapeInterface shape, double dx, double dy) {
        if (shape != null && shapes.contains(shape)) {
            shape.move(dx, dy);
        }
    }

    public void setShapePosition(ShapeInterface shape, double x, double y) {
        if (shape != null && shapes.contains(shape)) {
            shape.setPosition(x, y);
        }
    }

    public void changeStrokeColor(ShapeInterface shape, Color newColor) {
        if (shape != null && shapes.contains(shape)) {
            shape.setStrokeColor(newColor);
        }
    }

    public void changeFillColor(ShapeInterface shape, Color newColor) {
        if (shape != null && shapes.contains(shape)) {
            shape.setFillColor(newColor);
        }
    }
}
