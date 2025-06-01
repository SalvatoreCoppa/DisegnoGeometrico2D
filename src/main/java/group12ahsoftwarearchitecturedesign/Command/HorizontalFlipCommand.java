package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.AbstractShape;

public class HorizontalFlipCommand implements DrawingCommand {
    private final AbstractShape shape;
    private final double previousScaleY;

    public HorizontalFlipCommand(AbstractShape shape) {
        this.shape = shape;
        this.previousScaleY = shape.getNode().getScaleY(); // salva scala precedente
    }

    @Override
    public void execute() {
        shape.flipHorizontal();
    }

    @Override
    public void undo() {
        shape.getNode().setScaleY(previousScaleY);
    }
}
