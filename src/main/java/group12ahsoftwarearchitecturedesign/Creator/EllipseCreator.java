package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.EllipseShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * {@code EllipseCreator} è una classe che implementa l'interfaccia {@code ShapeCreator}
 * e si occupa della creazione di oggetti {@code EllipseShape}.
 * <p>
 * Utilizza i parametri forniti per inizializzare un'ellisse con coordinate, colore di contorno e colore di riempimento.
 * </p>
 *
 * @author Group12
 * @see ShapeCreator
 * @see EllipseShape
 */
public class EllipseCreator implements ShapeCreator {

    /**
     * Crea una nuova istanza di {@code EllipseShape} utilizzando le coordinate e i colori specificati.
     *
     * @param x1           coordinata X del primo punto (iniziale)
     * @param y1           coordinata Y del primo punto (iniziale)
     * @param x2           coordinata X del secondo punto (finale)
     * @param y2           coordinata Y del secondo punto (finale)
     * @param strokeColor  colore del contorno dell'ellisse
     * @param fillColor    colore di riempimento dell'ellisse
     * @return             una nuova istanza di {@code EllipseShape} che implementa {@code ShapeInterface}
     */
    @Override
    public ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor) {
        return new EllipseShape(x1, y1, x2, y2, strokeColor, fillColor);
    }
}
