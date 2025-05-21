package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * Interfaccia che definisce il contratto per la creazione di oggetti forma.
 * <p>
 * Le classi che implementano questa interfaccia devono fornire un metodo per creare
 * una forma definita da due punti e da specifici colori di contorno e riempimento.
 * È pensata per essere utilizzata nei contesti in cui si applica il pattern Factory,
 * consentendo la creazione di forme diverse in modo flessibile e modulare.
 */
public interface ShapeCreator {

    /**
     * Crea una nuova forma utilizzando le coordinate dei punti e i colori specificati.
     *
     * @param x1          coordinata x del primo punto
     * @param y1          coordinata y del primo punto
     * @param x2          coordinata x del secondo punto
     * @param y2          coordinata y del secondo punto
     * @param strokeColor colore del contorno della forma
     * @param fillColor   colore di riempimento della forma
     * @return un oggetto che implementa ShapeInterface
     */
    ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor);
}
