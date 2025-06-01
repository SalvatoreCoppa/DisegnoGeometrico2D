package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

public class MoveShapeCommand implements DrawingCommand {

    private final ShapeInterface shapeToMove;
    private final double dx, dy;
    private double oldX, oldY;

    public MoveShapeCommand(ShapeInterface shapeToMove, double dx, double dy) {
        this.shapeToMove = shapeToMove;
        this.dx = dx;
        this.dy = dy;
    }

    @Override
    public void execute() {
        if (shapeToMove != null) {
            oldX = shapeToMove.getX();
            oldY = shapeToMove.getY();
            shapeToMove.move(dx, dy); // Usa il metodo della shape
        }
    }

    @Override
    public void undo() {
        shapeToMove.setPosition(oldX, oldY); // Ripristina la posizione
    }
}
