package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.RectShape;

public class ResizeRectangleCommand implements DrawingCommand {

    private final DrawingModel model;
    private final RectShape rectangle;

    private final double newX, newY, newWidth, newHeight;
    private double oldX, oldY, oldWidth, oldHeight;

    public ResizeRectangleCommand(DrawingModel model, RectShape rectangle, double newX, double newY, double newWidth, double newHeight) {
        this.model = model;
        this.rectangle = rectangle;
        this.newX = newX;
        this.newY = newY;
        this.newWidth = newWidth;
        this.newHeight = newHeight;
    }

    @Override
    public void execute() {
        oldX = rectangle.getX();
        oldY = rectangle.getY();
        oldWidth = rectangle.getWidth();
        oldHeight = rectangle.getHeight();
        rectangle.setX(newX);
        rectangle.setY(newY);
        rectangle.setWidth(newWidth);
        rectangle.setHeight(newHeight);
        rectangle.updateNodePosition();
    }

    @Override
    public void undo() {
        rectangle.setX(oldX);
        rectangle.setY(oldY);
        rectangle.setWidth(oldWidth);
        rectangle.setHeight(oldHeight);
        rectangle.updateNodePosition();
    }
}
