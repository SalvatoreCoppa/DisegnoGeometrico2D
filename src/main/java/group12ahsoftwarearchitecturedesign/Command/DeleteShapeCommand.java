package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * Comando per cancellare una forma selezionata dal modello di disegno.
 * Il {@link DrawingModel} è il receiver della modifica.
 */
public class DeleteShapeCommand implements DrawingCommand {

    private final DrawingModel model;
    private final ShapeInterface shapeToDelete;

    /**
     * Costruisce un comando per cancellare una forma specifica dal modello.
     *
     * @param model          il modello di disegno da cui rimuovere la forma
     * @param shapeToDelete  la forma da cancellare
     */
    public DeleteShapeCommand(DrawingModel model, ShapeInterface shapeToDelete) {
        this.model = model;
        this.shapeToDelete = shapeToDelete;
    }

    /**
     * Esegue il comando rimuovendo la forma dal modello.
     */
    @Override
    public void execute() {
        if (shapeToDelete != null && model.getShapes().contains(shapeToDelete)) {
            model.removeShape(shapeToDelete);
        }
    }

    /**
     * Annulla l'operazione ripristinando la forma nel modello.
     */
    @Override
    public void undo() {
        if (shapeToDelete != null && !model.getShapes().contains(shapeToDelete)) {
            model.addShape(shapeToDelete);
        }
    }
}

