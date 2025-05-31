package group12ahsoftwarearchitecturedesign.Command;


import group12ahsoftwarearchitecturedesign.Shape.AbstractShape;

public class VerticalFlipCommand implements DrawingCommand {
    private AbstractShape shape;
    private double previousScaleX;

    public VerticalFlipCommand(AbstractShape shape) {
        this.shape = shape;
        this.previousScaleX = shape.getNode().getScaleX(); // salva scala precedente
    }

    @Override
    public void execute() {
        ((AbstractShape) shape).flipVertical();
    }

    @Override
    public void undo() {
        shape.getNode().setScaleX(previousScaleX);
    }
}


