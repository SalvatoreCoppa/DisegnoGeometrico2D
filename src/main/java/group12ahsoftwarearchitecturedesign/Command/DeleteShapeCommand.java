package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * Comando per cancellare una forma selezionata dal modello di disegno.
 */
public class DeleteShapeCommand implements DrawingCommand {

    private final DrawingModel model;
    private final ShapeInterface shapeToDelete;

    public DeleteShapeCommand(DrawingModel model, ShapeInterface shapeToDelete) {
        this.model = model;
        this.shapeToDelete = shapeToDelete;
    }

    @Override
    public void execute() {
        if (shapeToDelete != null && model.getShapes().contains(shapeToDelete)) {
            model.removeShape(shapeToDelete);
        }
    }

    @Override
    public void undo() {
        if (shapeToDelete != null && !model.getShapes().contains(shapeToDelete)) {
            model.addShape(shapeToDelete);
        }
    }
}

