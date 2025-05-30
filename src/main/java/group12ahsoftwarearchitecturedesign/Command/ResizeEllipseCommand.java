package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.EllipseShape;

/**
 * Comando per ridimensionare un'ellisse, aggiornando centro e raggi.
 */
public class ResizeEllipseCommand implements DrawingCommand {

    private final DrawingModel model;
    private final EllipseShape ellipse;

    private final double newCenterX, newCenterY, newRadiusX, newRadiusY;
    private double oldCenterX, oldCenterY, oldRadiusX, oldRadiusY;

    public ResizeEllipseCommand(DrawingModel model, EllipseShape ellipse, double newCenterX, double newCenterY, double newRadiusX, double newRadiusY) {
        this.model = model;
        this.ellipse = ellipse;
        this.newCenterX = newCenterX;
        this.newCenterY = newCenterY;
        this.newRadiusX = newRadiusX;
        this.newRadiusY = newRadiusY;
    }

    @Override
    public void execute() {
        oldCenterX = ellipse.getX();
        oldCenterY = ellipse.getY();
        oldRadiusX = ellipse.getRadiusX();
        oldRadiusY = ellipse.getRadiusY();
        ellipse.setX(newCenterX);
        ellipse.setY(newCenterY);
        ellipse.setRadiusX(newRadiusX);
        ellipse.setRadiusY(newRadiusY);
        ellipse.updateNode();
        ellipse.updateNodePosition();
    }

    @Override
    public void undo() {
        ellipse.setX(oldCenterX);
        ellipse.setY(oldCenterY);
        ellipse.setRadiusX(oldRadiusX);
        ellipse.setRadiusY(oldRadiusY);
        ellipse.updateNode();
    }

}
