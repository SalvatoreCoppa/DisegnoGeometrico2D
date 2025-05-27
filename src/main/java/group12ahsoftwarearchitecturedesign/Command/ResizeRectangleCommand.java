package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.RectShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

public class ResizeRectangleCommand implements DrawingCommand {
    private final DrawingModel model;
    private final RectShape RectangleToModify;
    private final double newWidth, newHeight;
    private double oldWidth, oldHeight;

    public ResizeRectangleCommand(DrawingModel model, RectShape shapeToModify, double newWidth, double newHeight) {
        this.model = model;
        this.RectangleToModify = shapeToModify;
        this.newWidth = newWidth;
        this.newHeight = newHeight;
    }

    @Override
    public void execute() {
        oldWidth = RectangleToModify.getWidth();
        oldHeight = RectangleToModify.getHeight();
        model.changeRectangleSize( RectangleToModify,newWidth,newHeight);
    }

    @Override
    public void undo(){
     model.changeRectangleSize( RectangleToModify,oldWidth,oldHeight);
    }
}
