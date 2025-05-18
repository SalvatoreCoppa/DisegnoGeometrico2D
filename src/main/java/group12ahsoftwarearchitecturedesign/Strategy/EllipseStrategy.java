package group12ahsoftwarearchitecturedesign.Strategy;

import group12ahsoftwarearchitecturedesign.Creator.ShapeCreator;
import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * {@code EllipseStrategy} è una strategia di disegno che permette la creazione e l'aggiunta
 * di ellissi al modello di disegno tramite click dell'utente.
 * <p>
 * Implementa l'interfaccia {@code DrawingStrategy} e utilizza un {@code ShapeCreator}
 * per istanziare ellissi con dimensioni predefinite.
 * </p>
 *
 * @author Group12
 * @see DrawingStrategy
 * @see ShapeCreator
 * @see DrawingModel
 */
public class EllipseStrategy implements DrawingStrategy {

    // Raggio orizzontale e verticale predefiniti per l'ellisse
    private static final double RADIUS_X = 50;
    private static final double RADIUS_Y = 30;

    private final DrawingModel model;
    private final ShapeCreator creator;
    private Color strokeColor;
    private Color fillColor;

    /**
     * Costruttore della strategia per il disegno di ellissi.
     *
     * @param model   il modello di disegno a cui verrà aggiunta la forma
     * @param creator il creatore di forme che genera istanze di ellisse
     */
    public EllipseStrategy(DrawingModel model, ShapeCreator creator) {
        this.model = model;
        this.creator = creator;
    }

    /**
     * Imposta il colore del contorno per l'ellisse da disegnare.
     *
     * @param strokeColor colore del contorno
     */
    @Override
    public void setStrokeColor(Color strokeColor) {
        this.strokeColor = strokeColor;
    }

    /**
     * Imposta il colore di riempimento per l'ellisse da disegnare.
     *
     * @param fillColor colore di riempimento
     */
    @Override
    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
    }

    /**
     * Gestisce il click dell'utente sulla tela: crea una nuova ellisse centrata
     * nelle coordinate fornite con i colori e i raggi predefiniti, e la aggiunge al modello.
     *
     * @param x coordinata X del punto cliccato
     * @param y coordinata Y del punto cliccato
     */
    @Override
    public void handleClick(double x, double y) {
        ShapeInterface shape = creator.createShape(x, y, RADIUS_X, RADIUS_Y, strokeColor, fillColor);
        model.addShape(shape);
    }

    /**
     * Metodo previsto dall'interfaccia {@code DrawingStrategy}.
     * Non implementa alcuna logica di reset in questa strategia.
     */
    @Override
    public void reset() {
        // Nessuna azione necessaria per il reset in questa strategia
    }
}
