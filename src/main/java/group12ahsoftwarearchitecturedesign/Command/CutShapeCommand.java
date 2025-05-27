package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

public class CutShapeCommand implements DrawingCommand {
    private final DrawingModel model;
    private final ShapeInterface original;
    private ShapeInterface clipboard;
    private boolean wasExecuted = false;

    public CutShapeCommand(DrawingModel model, ShapeInterface original) {
        this.model = model;
        this.original = original;
    }

    @Override
    public void execute() {
        if (original != null && model.getShapes().contains(original)) {
            clipboard = original.duplicate();
            model.removeShape(original);
            wasExecuted = true;
        }
    }

    @Override
    public void undo() {
        if (wasExecuted && original != null && !model.getShapes().contains(original)) {
            model.addShape(original);
        }
    }

    public ShapeInterface getClipboard() {
        return clipboard;
    }
}
