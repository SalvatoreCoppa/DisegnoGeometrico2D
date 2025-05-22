package group12ahsoftwarearchitecturedesign;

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
}
