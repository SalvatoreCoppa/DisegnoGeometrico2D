package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.LineShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * {@code LineCreator} è una classe concreta che implementa l'interfaccia {@link ShapeCreator}.
 *
 * <p>Si occupa della creazione di nuove istanze di {@link LineShape}, rappresentanti linee geometriche
 * tra due punti specificati.</p>
 *
 * <p>Fa parte del pattern <strong>Factory Method</strong>, permettendo di delegare la logica
 * di creazione delle figure geometriche a classi specializzate.</p>
 */
public class LineCreator implements ShapeCreator {

    /**
     * Crea una nuova linea con estremi e colore specificati.
     *
     * @param x1          coordinata X del punto iniziale
     * @param y1          coordinata Y del punto iniziale
     * @param x2          coordinata X del punto finale
     * @param y2          coordinata Y del punto finale
     * @param strokeColor colore del contorno (linea)
     * @param fillColor   non utilizzato per le linee, può essere ignorato
     * @return un'istanza di {@link LineShape} che implementa {@link ShapeInterface}
     */
    @Override
    public ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor) {
        return new LineShape(x1, y1, x2, y2, strokeColor);
    }
}
