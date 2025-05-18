package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.LineShape;
import group12ahsoftwarearchitecturedesign.Shape.RectShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * Implementazione concreta dell'interfaccia {@link ShapeCreator} per la creazione di rettangoli.
 * Utilizza il pattern Factory per generare oggetti {@link RectShape}.
 */
public class RectCreator implements ShapeCreator {

    /**
     * Crea un nuovo oggetto RectShape utilizzando le coordinate e i colori specificati.
     *
     * @param x1 coordinata x del punto di applicazione (es. angolo superiore sinistro)
     * @param y1 coordinata y del punto di applicazione
     * @param x2 larghezza del rettangolo
     * @param y2 altezza del rettangolo
     * @param strokeColor colore del contorno della forma
     * @param fillColor colore di riempimento della forma
     * @return un oggetto ShapeInterface che rappresenta un rettangolo
     */
    public ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor){
        return new RectShape(x1, y1, x2, y2, strokeColor, fillColor);
    }



    
}
