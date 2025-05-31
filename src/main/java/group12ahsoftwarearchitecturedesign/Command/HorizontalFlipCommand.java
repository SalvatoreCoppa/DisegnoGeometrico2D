package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.AbstractShape;

public class HorizontalFlipCommand implements DrawingCommand {
    private AbstractShape shape;
    private double previousScaleY;

    public HorizontalFlipCommand(AbstractShape shape) {
        this.shape = shape;
        this.previousScaleY = shape.getNode().getScaleY(); // salva scala precedente
    }

    @Override
    public void execute() {
        ((AbstractShape) shape).flipHorizontal();
    }

    @Override
    public void undo() {
        shape.getNode().setScaleY(previousScaleY);
    }
}
