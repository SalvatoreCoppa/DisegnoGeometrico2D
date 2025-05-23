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

    public void removeShape(ShapeInterface shape) {
        shapes.remove(shape);
    }

    /**
     * Trova la forma associata a un nodo JavaFX specifico.
     *
     * @param node il nodo grafico selezionato
     * @return la forma corrispondente, oppure null se non trovata
     */
    public ShapeInterface findByNode(javafx.scene.Node node) {
        for (ShapeInterface shape : shapes) {
            if (shape.getNode() == node) {
                return shape;
            }
        }
        return null;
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
     * Cambia il colore del contorno di una forma.
     *
     * @param shape la forma da modificare
     * @param newColor il nuovo colore da applicare
     */
    public void changeStrokeColor(ShapeInterface shape, Color newColor) {
        shape.setStrokeColor(newColor);
    }

    /**
     * Alias per coerenza con il nome usato nel comando.
     * Può essere utile per differenziare eventualmente la sorgente della modifica.
     */
    public void changeStrokeColorCommand(ShapeInterface shape, Color newColor) {
        changeStrokeColor(shape, newColor);
    }

    /**
     * Cambia il colore del contorno di una forma.
     *
     * @param shape la forma da modificare
     * @param newColor il nuovo colore da applicare
     */
    public void changeFillColor(ShapeInterface shape, Color newColor) {
        shape.setFillColor(newColor);
    }

    /**
     * Alias per coerenza con il nome usato nel comando.
     * Può essere utile per differenziare eventualmente la sorgente della modifica.
     */
    public void changeFillColorCommand(ShapeInterface shape, Color newColor) {
        changeFillColor(shape, newColor);
    }
}
