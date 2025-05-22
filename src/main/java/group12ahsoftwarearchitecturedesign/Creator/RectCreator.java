package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.RectShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * {@code RectCreator} è una classe concreta che implementa l'interfaccia {@link ShapeCreator}.
 *
 * <p>La sua responsabilità è creare istanze di {@link RectShape}, che rappresentano rettangoli
 * con posizione, dimensioni e colori specificati.</p>
 *
 * <p>Questa classe fa parte del pattern <strong>Factory Method</strong>, permettendo di
 * astrarre la logica di creazione delle figure geometriche dal codice che le utilizza.</p>
 */
public class RectCreator implements ShapeCreator {

    /**
     * Crea un nuovo rettangolo con i parametri forniti.
     *
     * @param x           coordinata X dell'angolo superiore sinistro
     * @param y           coordinata Y dell'angolo superiore sinistro
     * @param width       larghezza del rettangolo
     * @param height      altezza del rettangolo
     * @param strokeColor colore del contorno
     * @param fillColor   colore di riempimento
     * @return un'istanza di {@link RectShape} che implementa {@link ShapeInterface}
     */
    @Override
    public ShapeInterface createShape(double x, double y, double width, double height, Color strokeColor, Color fillColor) {
        return new RectShape(x, y, width, height, strokeColor, fillColor);
    }
}
