package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * Interfaccia che definisce il contratto per la creazione di oggetti forma.
 * <p>
 * Le classi che implementano questa interfaccia devono fornire un metodo per creare
 * una forma specifica, utilizzando quattro coordinate e due colori (bordo e riempimento).
 * <p>
 * L'interpretazione dei parametri numerici varia in base alla forma:
 * - Rettangolo: x1 e y1 indicano il punto superiore sinistro, x2 e y2 indicano larghezza e altezza.
 * - Ellisse: x1 e y1 rappresentano il centro, x2 e y2 sono i raggi orizzontale e verticale.
 * - Linea: x1, y1 e x2, y2 sono le coordinate dei due estremi della linea.
 * <p>
 * Questa interfaccia segue il pattern Factory e consente la creazione di forme in modo flessibile e modulare.
 */
public interface ShapeCreator {

    /**
     * Crea una nuova forma utilizzando i parametri numerici e i colori specificati.
     *
     * @param x1          primo parametro geometrico (significato variabile in base alla forma)
     * @param y1          secondo parametro geometrico
     * @param x2          terzo parametro geometrico
     * @param y2          quarto parametro geometrico
     * @param strokeColor colore del contorno della forma
     * @param fillColor   colore di riempimento della forma
     * @return un oggetto che implementa ShapeInterface
     */
    ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor);
}
