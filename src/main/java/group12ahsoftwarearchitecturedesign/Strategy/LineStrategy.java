package group12ahsoftwarearchitecturedesign.Strategy;

import group12ahsoftwarearchitecturedesign.Creator.ShapeCreator;
import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * Strategia per la creazione e gestione del disegno di linee tramite due click successivi.
 * Implementa l'interfaccia {@link DrawingStrategy} utilizzando un {@link ShapeCreator} per generare la linea.
 */
public class LineStrategy implements DrawingStrategy {
    private final DrawingModel model;
    private final ShapeCreator creator;
    private double startX;
    private double startY;
    private boolean firstClickDone = false;

    private Color strokeColor;
    private Color fillColor;

    /**
     * Costruttore che inizializza la strategia con un modello e un creatore di forme.
     *
     * @param model   Il modello che gestisce le forme disegnate.
     * @param creator Il factory utilizzato per creare la linea.
     */
    public LineStrategy(DrawingModel model, ShapeCreator creator) {
        this.model = model;
        this.creator = creator;
    }

    /**
     * Imposta il colore del bordo per la linea da disegnare.
     *
     * @param strokeColor Colore del bordo.
     */
    @Override
    public void setStrokeColor(Color strokeColor) {
        this.strokeColor = strokeColor;
    }

    /**
     * Imposta il colore di riempimento.
     * Nota: il colore di riempimento non viene utilizzato per le linee,
     * ma è incluso per conformità con l'interfaccia.
     *
     * @param fillColor Colore di riempimento (ignorato per le linee).
     */
    @Override
    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
    }

    /**
     * Gestisce il click dell'utente sul canvas.
     * Il primo click imposta il punto iniziale, il secondo click crea la linea
     * tra il punto iniziale e quello finale e la aggiunge al modello.
     *
     * @param x Coordinata X del click.
     * @param y Coordinata Y del click.
     */
    @Override
    public void handleClick(double x, double y) {
        System.out.println("Click ricevuto - firstClickDone: " + firstClickDone);
        if (!firstClickDone) {
            startX = x;
            startY = y;
            firstClickDone = true;
        } else {
            ShapeInterface shape = creator.createShape(startX, startY, x, y, strokeColor, fillColor);
            model.addShape(shape);
            firstClickDone = false;
        }
    }

    /**
     * Reimposta lo stato interno della strategia,
     * annullando un eventuale primo click già avvenuto.
     */
    @Override
    public void reset() {
        firstClickDone = false;
    }

}