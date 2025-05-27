package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.RectShape;

/**
 * Implementa un comando per ridimensionare una forma rettangolare nel modello di disegno.
 * Questo comando registra le dimensioni originali della forma prima di applicare le nuove,
 * consentendo di annullare l'operazione di ridimensionamento.
 */
public class ResizeRectangleCommand implements DrawingCommand {
    /**
     * Il modello di disegno su cui verrà eseguita l'operazione di ridimensionamento.
     */
    private final DrawingModel model;
    /**
     * La forma rettangolare da modificare.
     */
    private final RectShape RectangleToModify;
    /**
     * La nuova larghezza da applicare alla forma.
     */
    private final double newWidth;
    /**
     * La nuova altezza da applicare alla forma.
     */
    private final double newHeight;
    /**
     * La larghezza originale della forma prima dell'esecuzione del comando, utilizzata per l'undo.
     */
    private double oldWidth;
    /**
     * L'altezza originale della forma prima dell'esecuzione del comando, utilizzata per l'undo.
     */
    private double oldHeight;

    /**
     * Costruisce un nuovo comando per ridimensionare un rettangolo.
     *
     * @param model         Il {@link DrawingModel} contenente il rettangolo.
     * @param shapeToModify La {@link RectShape} che deve essere ridimensionata.
     * @param newWidth      La nuova larghezza desiderata per il rettangolo.
     * @param newHeight     La nuova altezza desiderata per il rettangolo.
     */
    public ResizeRectangleCommand(DrawingModel model, RectShape shapeToModify, double newWidth, double newHeight) {
        this.model = model;
        this.RectangleToModify = shapeToModify;
        this.newWidth = newWidth;
        this.newHeight = newHeight;
    }

    /**
     * Esegue il comando di ridimensionamento.
     * Memorizza le dimensioni correnti del rettangolo come valori "old" e poi aggiorna
     * le dimensioni del rettangolo nel modello con i valori {@code newWidth} e {@code newHeight}.
     */
    @Override
    public void execute() {
        oldWidth = RectangleToModify.getWidth();
        oldHeight = RectangleToModify.getHeight();
        model.changeRectangleSize(RectangleToModify, newWidth, newHeight);
    }

    /**
     * Annulla l'esecuzione del comando di ridimensionamento.
     * Ripristina le dimensioni del rettangolo ai valori {@code oldWidth} e {@code oldHeight}
     * che erano state memorizzate prima dell'esecuzione del comando.
     */
    @Override
    public void undo() {
        model.changeRectangleSize(RectangleToModify, oldWidth, oldHeight);
    }
}