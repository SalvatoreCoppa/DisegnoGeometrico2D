package group12ahsoftwarearchitecturedesign.Command;


import group12ahsoftwarearchitecturedesign.Shape.AbstractShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

public class VerticalFlipCommand implements DrawingCommand {
    private final ShapeInterface shape;
    private final double previousScaleX;

    public VerticalFlipCommand(ShapeInterface shape) {
        this.shape = shape;
        this.previousScaleX = shape.getScaleX();
    }

    @Override
    public void execute() {
        shape.flipVertical();
    }

    @Override
    public void undo() {
        shape.setScaleX(previousScaleX);
    }
}



