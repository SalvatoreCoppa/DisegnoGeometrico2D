package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.LineShape;

/**
 * Implementa un comando per ridimensionare una forma a linea nel modello di disegno.
 * Questo comando permette di modificare le coordinate dei punti iniziale e finale della linea.
 * Registra le coordinate originali della linea prima di applicare le nuove,
 * consentendo di annullare l'operazione di ridimensionamento.
 */
public class ResizeLineCommand implements DrawingCommand {
    /**
     * Il modello di disegno su cui verrà eseguita l'operazione di ridimensionamento.
     */
    private final DrawingModel model;
    /**
     * La forma a linea da modificare.
     */
    private final LineShape lineToModify;
    /**
     * La nuova coordinata X del punto iniziale della linea.
     */
    private final double X;
    /**
     * La nuova coordinata Y del punto iniziale della linea.
     */
    private final double Y;
    /**
     * La nuova coordinata X del punto finale della linea.
     */
    private final double X2;
    /**
     * La nuova coordinata Y del punto finale della linea.
     */
    private final double Y2;
    /**
     * La coordinata X originale del punto iniziale della linea prima dell'esecuzione del comando, utilizzata per l'undo.
     */
    private double oldX1;
    /**
     * La coordinata Y originale del punto iniziale della linea prima dell'esecuzione del comando, utilizzata per l'undo.
     */
    private double oldY1;
    /**
     * La coordinata X originale del punto finale della linea prima dell'esecuzione del comando, utilizzata per l'undo.
     */
    private double oldX2;
    /**
     * La coordinata Y originale del punto finale della linea prima dell'esecuzione del comando, utilizzata per l'undo.
     */
    private double oldY2;

    /**
     * Costruisce un nuovo comando per ridimensionare una linea.
     *
     * @param model         Il {@link DrawingModel} contenente la linea.
     * @param shapeToModify La {@link LineShape} che deve essere ridimensionata.
     * @param newX          La nuova coordinata X del punto iniziale.
     * @param newY          La nuova coordinata Y del punto iniziale.
     * @param newX2         La nuova coordinata X del punto finale.
     * @param newY2         La nuova coordinata Y del punto finale.
     */
    public ResizeLineCommand(DrawingModel model, LineShape shapeToModify, double newX, double newY, double newX2, double newY2) {
        this.model = model;
        this.lineToModify = shapeToModify;
        this.X = newX;
        this.Y = newY;
        this.X2 = newX2;
        this.Y2 = newY2;
    }

    /**
     * Esegue il comando di ridimensionamento della linea.
     * Memorizza le coordinate correnti della linea come valori "old" e poi aggiorna
     * le coordinate della linea nel modello con i nuovi valori specificati.
     */
    @Override
    public void execute() {
        oldX1 = lineToModify.getX();
        oldY1 = lineToModify.getY();
        oldX2 = lineToModify.getX2();
        oldY2 = lineToModify.getY2();
        model.changeLineSize(lineToModify, X, Y, X2, Y2);
    }

    /**
     * Annulla l'esecuzione del comando di ridimensionamento della linea.
     * Ripristina le coordinate della linea ai valori "old" (originali)
     * che erano state memorizzate prima dell'esecuzione del comando.
     */
    @Override
    public void undo() {
        model.changeLineSize(lineToModify, oldX1, oldY1, oldX2, oldY2);
    }
}