package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.EllipseShape;

public class ResizeEllipseCommand implements DrawingCommand{
    private final DrawingModel model;
    private final EllipseShape EllipseToModify;
    private final double newRadiusX,newRadiusY;
    private double oldRadiusX;
    private double oldRadiusY;

    public ResizeEllipseCommand(DrawingModel model, EllipseShape shapeToModify, double newRadiusX, double newRadiusY) {
        this.model = model;
        this.EllipseToModify = (EllipseShape)shapeToModify;
        this.newRadiusX = newRadiusX;
        this.newRadiusY = newRadiusY;
    }

    @Override
    public void execute() {
       oldRadiusX= EllipseToModify.getRadiusX();
       oldRadiusY=EllipseToModify.getRadiusY();
        model.changeEllipseSize(EllipseToModify,newRadiusX,newRadiusY);
    }

    @Override
    public void undo() {
      model.changeEllipseSize(EllipseToModify,oldRadiusX,oldRadiusY);
    }
}
