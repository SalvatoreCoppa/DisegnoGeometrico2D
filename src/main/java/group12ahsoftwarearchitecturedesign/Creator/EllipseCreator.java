package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.EllipseShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * {@code EllipseCreator} è una classe concreta che implementa l'interfaccia {@link ShapeCreator}.
 *
 * <p>Il suo scopo è creare nuove istanze di {@link EllipseShape}, incapsulando
 * il processo di costruzione e delegando la creazione a un oggetto specializzato.</p>
 *
 * <p>Fa parte del pattern <strong>Factory Method</strong>, permettendo di astrarre
 * la creazione delle figure geometriche dal resto dell'applicazione.</p>
 */
public class EllipseCreator implements ShapeCreator {

    /**
     * Crea una nuova ellisse con i parametri specificati.
     *
     * @param centerX     coordinata X del centro
     * @param centerY     coordinata Y del centro
     * @param radiusX     raggio sull'asse X
     * @param radiusY     raggio sull'asse Y
     * @param strokeColor colore del contorno
     * @param fillColor   colore di riempimento
     * @return un'istanza di {@link EllipseShape} che implementa {@link ShapeInterface}
     */
    @Override
    public ShapeInterface createShape(double centerX, double centerY, double radiusX, double radiusY, Color strokeColor, Color fillColor) {
        return new EllipseShape(centerX, centerY, radiusX, radiusY, strokeColor, fillColor);
    }
}
