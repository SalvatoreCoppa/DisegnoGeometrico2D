package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

public class RotateCommand implements DrawingCommand {
    private final ShapeInterface shape;
    private final double oldAngle;
    private final double newAngle;

    public RotateCommand(ShapeInterface shape, double oldAngle, double newAngle) {
        this.shape = shape;
        this.oldAngle = oldAngle;
        this.newAngle = newAngle;
    }

    @Override
    public void execute() {
        shape.setRotation(newAngle);
    }

    @Override
    public void undo() {
        shape.setRotation(oldAngle);
    }
}


