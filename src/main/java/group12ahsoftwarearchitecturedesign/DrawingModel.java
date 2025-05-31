package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Shape.*;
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

    /**
     * Modifica le dimensioni e la posizione di una forma Linea.
     * Aggiorna le coordinate dei punti iniziale e finale della linea.
     *
     * @param lineShape La {@link LineShape} da modificare.
     * @param newX      La nuova coordinata X del punto di inizio della linea.
     * @param newY      La nuova coordinata Y del punto di inizio della linea.
     * @param newX2     La nuova coordinata X del punto di fine della linea.
     * @param newY2     La nuova coordinata Y del punto di fine della linea.
     */
    public void changeLineSize(LineShape lineShape, double newX, double newY, double newX2, double newY2) {
        if (lineShape != null && shapes.contains(lineShape)) {
            lineShape.setX(newX);
            lineShape.setY(newY);
            lineShape.setX2(newX2);
            lineShape.setY2(newY2);
            lineShape.updateNodePosition();
            lineShape.getNode(); // Assicura che il nodo grafico sia aggiornato
        }
    }

    /**
     * Modifica le dimensioni di una forma Rettangolo.
     * Aggiorna la larghezza e l'altezza del rettangolo.
     *
     * @param rectangleToModify La {@link RectShape} da modificare.
     * @param newWidth          La nuova larghezza del rettangolo.
     * @param newHeight         La nuova altezza del rettangolo.
     */
    public void changeRectangleSize(RectShape rectangleToModify, double newWidth, double newHeight) {
        rectangleToModify.setWidth(newWidth);
        rectangleToModify.setHeight(newHeight);
        rectangleToModify.getNode(); // Assicura che il nodo grafico sia aggiornato
    }

    /**
     * Modifica le dimensioni di una forma Ellisse.
     * Aggiorna i raggi X e Y dell'ellisse.
     *
     * @param ellipseToModify La {@link EllipseShape} da modificare.
     * @param newRadiusX      Il nuovo raggio X dell'ellisse.
     * @param newRadiusY      Il nuovo raggio Y dell'ellisse.
     */
    public void changeEllipseSize(EllipseShape ellipseToModify, double newRadiusX, double newRadiusY) {
        ellipseToModify.setRadiusX(newRadiusX);
        ellipseToModify.setRadiusY(newRadiusY);
        ellipseToModify.updateNodePosition();
        ellipseToModify.getNode(); // Assicura che il nodo grafico sia aggiornato
    }

    /**
     * Modifica il contenuto testuale di una forma TextShape.
     *
     * @param textShape  La {@link TextShape} da modificare.
     * @param newContent Il nuovo contenuto testuale.
     */
    public void changeTextContent(TextShape textShape, String newContent) {
        if (textShape != null && shapes.contains(textShape)) {
            textShape.setContent(newContent);
            textShape.getNode(); // Assicura che il nodo grafico sia aggiornato
        }
    }

    /**
     * Modifica la dimensione del font di una forma TextShape.
     *
     * @param textShape   La {@link TextShape} da modificare.
     * @param newFontSize La nuova dimensione del font.
     */
    public void changeTextFontSize(TextShape textShape, int newFontSize) {
        if (textShape != null && shapes.contains(textShape)) {
            textShape.setFontSize(newFontSize);
            textShape.getNode(); // Assicura che il nodo grafico sia aggiornato
        }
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
