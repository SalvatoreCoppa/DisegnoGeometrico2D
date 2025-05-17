package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.LineShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * Implementazione concreta dell'interfaccia {@link ShapeCreator} per la creazione di linee.
 * Utilizza il pattern Factory per generare oggetti {@link LineShape}.
 */
public class LineCreator implements ShapeCreator {

    /**
     * Crea una nuova istanza di {@link LineShape} con i parametri specificati.
     *
     * @param x1           Coordinata X del punto iniziale della linea.
     * @param y1           Coordinata Y del punto iniziale della linea.
     * @param x2           Coordinata X del punto finale della linea.
     * @param y2           Coordinata Y del punto finale della linea.
     * @param strokeColor  Colore del bordo della linea.
     * @param fillColor    Colore di riempimento (non utilizzato per le linee, ma mantenuto per compatibilità).
     * @return Una nuova istanza di {@link LineShape}.
     */
    public ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor) {
        return new LineShape(x1, y1, x2, y2, strokeColor);
    }

}