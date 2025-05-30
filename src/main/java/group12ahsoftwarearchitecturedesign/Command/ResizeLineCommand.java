package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.LineShape;

/**
 * Comando per ridimensionare una linea, aggiornando i due estremi.
 */
public class ResizeLineCommand implements DrawingCommand {

    private final DrawingModel model;
    private final LineShape line;

    private final double newX1, newY1, newX2, newY2;
    private double oldX1, oldY1, oldX2, oldY2;

    public ResizeLineCommand(DrawingModel model, LineShape line, double newX1, double newY1, double newX2, double newY2) {
        this.model = model;
        this.line = line;
        this.newX1 = newX1;
        this.newY1 = newY1;
        this.newX2 = newX2;
        this.newY2 = newY2;
    }

    @Override
    public void execute() {
        oldX1 = line.getX();
        oldY1 = line.getY();
        oldX2 = line.getX2();
        oldY2 = line.getY2();
        line.setX(newX1);
        line.setY(newY1);
        line.setX2(newX2);
        line.setY2(newY2);
        line.updateNodePosition();
    }

    @Override
    public void undo() {
        line.setX(oldX1);
        line.setY(oldY1);
        line.setX2(oldX2);
        line.setY2(oldY2);
        line.updateNodePosition();
    }
}
