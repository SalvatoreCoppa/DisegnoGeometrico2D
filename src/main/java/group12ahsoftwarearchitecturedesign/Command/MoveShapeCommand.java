package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.DrawingModel;

/**
 * Comando per spostare una forma selezionata nell'area di disegno.
 */
public class MoveShapeCommand implements DrawingCommand {

    private final DrawingModel model;
    private final ShapeInterface shapeToMove;
    private final double dx, dy;
    private double oldX, oldY;

    public MoveShapeCommand(DrawingModel model, ShapeInterface shapeToMove, double dx, double dy) {
        this.model = model;
        this.shapeToMove = shapeToMove;
        this.dx = dx;
        this.dy = dy;
    }

    @Override
    public void execute() {
        if (shapeToMove != null) {
            oldX = shapeToMove.getX();
            oldY = shapeToMove.getY();
            model.moveShape(shapeToMove, dx, dy);
        }
    }

    @Override
    public void undo() {
        model.setShapePosition(shapeToMove, oldX, oldY);
    }
}
