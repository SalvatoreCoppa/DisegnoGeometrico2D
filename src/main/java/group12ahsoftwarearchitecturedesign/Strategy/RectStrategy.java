package group12ahsoftwarearchitecturedesign.Strategy;

import group12ahsoftwarearchitecturedesign.Creator.ShapeCreator;
import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * Strategia di disegno per la creazione di rettangoli.
 * Quando l'utente clicca su una posizione, viene creato un rettangolo
 * con dimensioni predefinite e colori specificati, e aggiunto al modello.
 */
public class RectStrategy implements DrawingStrategy {

    /**
     * Larghezza fissa del rettangolo da disegnare.
     */
    private static final double WIDTH = 100;

    /**
     * Altezza fissa del rettangolo da disegnare.
     */
    private static final double HEIGHT = 60;

    /**
     * Modello dei dati che contiene tutte le forme disegnate.
     */
    private final DrawingModel model;

    /**
     * Creatore di forme che genera l'oggetto ShapeInterface.
     */
    private final ShapeCreator creator;

    /**
     * Colore del contorno del rettangolo.
     */
    private Color strokeColor;

    /**
     * Colore di riempimento del rettangolo.
     */
    private Color fillColor;

    /**
     * Costruttore della strategia per disegnare rettangoli.
     *
     * @param model   il modello in cui aggiungere le forme create
     * @param creator il creatore responsabile della generazione della forma rettangolare
     */
    public RectStrategy(DrawingModel model, ShapeCreator creator) {
        this.model = model;
        this.creator = creator;
    }

    /**
     * Imposta il colore del contorno per il rettangolo.
     *
     * @param strokeColor il colore del contorno
     */
    @Override
    public void setStrokeColor(Color strokeColor) {
        this.strokeColor = strokeColor;
    }

    /**
     * Imposta il colore di riempimento per il rettangolo.
     *
     * @param fillColor il colore di riempimento
     */
    @Override
    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
    }

    /**
     * Gestisce il clic dell'utente creando un rettangolo nella posizione specificata
     * e lo aggiunge al modello.
     *
     * @param x la coordinata orizzontale del clic
     * @param y la coordinata verticale del clic
     */
    @Override
    public void handleClick(double x, double y) {
        ShapeInterface shape = creator.createShape(x, y, WIDTH, HEIGHT, strokeColor, fillColor);
        model.addShape(shape);
    }

    /**
     * Reimposta lo stato interno della strategia.
     * In questa implementazione non è richiesta alcuna azione.
     */
    @Override
    public void reset() {
        // Nessuna operazione necessaria
    }
}
