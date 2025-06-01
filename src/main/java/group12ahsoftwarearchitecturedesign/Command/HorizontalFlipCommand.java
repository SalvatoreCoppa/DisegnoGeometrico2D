package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

public class HorizontalFlipCommand implements DrawingCommand {
    private final ShapeInterface shape;
    private final double previousScaleY;

    public HorizontalFlipCommand(ShapeInterface shape) {
        this.shape = shape;
        this.previousScaleY = shape.getScaleY(); // usa interfaccia
    }

    @Override
    public void execute() {
        shape.flipHorizontal();
    }

    @Override
    public void undo() {
        shape.setScaleY(previousScaleY);
    }
}
