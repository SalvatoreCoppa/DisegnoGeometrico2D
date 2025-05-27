package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * Comando per incollare una forma nel modello.
 * Aggiunge una nuova copia della forma e supporta l'annullamento.
 */
public class PasteShapeCommand implements DrawingCommand {

    private final DrawingModel model;
    private final ShapeInterface shapeToPaste;

    public PasteShapeCommand(DrawingModel model, ShapeInterface shapeToPaste) {
        this.model = model;
        this.shapeToPaste = shapeToPaste;
    }

    @Override
    public void execute() {
        model.addShape(shapeToPaste);
    }

    @Override
    public void undo() {
        model.removeShape(shapeToPaste);
    }
}
