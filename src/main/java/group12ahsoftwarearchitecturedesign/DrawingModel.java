package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Shape.EllipseShape;
import group12ahsoftwarearchitecturedesign.Shape.LineShape;
import group12ahsoftwarearchitecturedesign.Shape.RectShape;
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

    /**
     * Sposta una forma di un certo offset (dx, dy) rispetto alla sua posizione attuale.
     *
     * @param shape la forma da spostare
     * @param dx    lo spostamento orizzontale
     * @param dy    lo spostamento verticale
     */
    public void moveShape(ShapeInterface shape, double dx, double dy) {
        if (shape != null && shapes.contains(shape)) {
            shape.move(dx, dy);
        }
    }

    /**
     * Imposta una nuova posizione assoluta per una forma.
     *
     * @param shape la forma da posizionare
     * @param x     la nuova coordinata x
     * @param y     la nuova coordinata y
     */
    public void setShapePosition(ShapeInterface shape, double x, double y) {
        if (shape != null && shapes.contains(shape)) {
            shape.setPosition(x, y);
        }
    }

    /**
     * Cambia il colore del bordo di una forma.
     *
     * @param shape    la forma di cui cambiare il colore del bordo
     * @param newColor il nuovo colore da applicare
     */
    public void changeStrokeColor(ShapeInterface shape, Color newColor) {
        if (shape != null && shapes.contains(shape)) {
            shape.setStrokeColor(newColor);
        }
    }

    /**
     * Cambia il colore di riempimento di una forma.
     *
     * @param shape    la forma di cui cambiare il colore di riempimento
     * @param newColor il nuovo colore da applicare
     */
    public void changeFillColor(ShapeInterface shape, Color newColor) {
        if (shape != null && shapes.contains(shape)) {
            shape.setFillColor(newColor);
        }
    }

    public void changeLineSize(LineShape lineShape, double newX, double newY, double newX2, double newY2) {
        if (lineShape != null && shapes.contains(lineShape)) {
            lineShape.setX(newX);
            lineShape.setY(newY);
            lineShape.setX2(newX2);
            lineShape.setY2(newY2);
            lineShape.updateNodePosition();
            lineShape.getNode();
        }
    }


    public void changeRectangleSize(RectShape rectangleToModify, double newWidth, double newHeight) {
        rectangleToModify.setWidth(newWidth);
        rectangleToModify.setHeight(newHeight);
        rectangleToModify.getNode();
    }
    public void changeEllipseSize(EllipseShape ellipseToModify, double newRadiusX, double newRadiusY ) {
        ellipseToModify.setRadiusX(newRadiusX);
        ellipseToModify.setRadiusY(newRadiusY);
        ellipseToModify.updateNodePosition();
        ellipseToModify.getNode();
    }
}
