package group12ahsoftwarearchitecturedesign.Command;


import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.LineShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

public class ResizeLineCommand implements DrawingCommand {
    private final DrawingModel model;
    private final LineShape lineToModify;
    private final double X,Y,X2,Y2;
    private double oldX2,oldY2,oldX1,oldY1;

    public ResizeLineCommand(DrawingModel model, LineShape shapeToModify, double newX,double newY,double newX2,double newY2) {
        this.model = model;
        this.lineToModify = shapeToModify;
        this.X = newX;
        this.Y = newY;
        this.X2 = newX2;
        this.Y2 = newY2;
    }

    @Override
    public void execute() {
        oldX1=lineToModify.getX();
        oldY1=lineToModify.getY();
        oldX2=lineToModify.getX2();
        oldY2=lineToModify.getY2();
        model.changeLineSize( (LineShape)lineToModify,X,Y,X2,Y2);
    }

    @Override
    public void undo() {
     model.changeLineSize(lineToModify,oldX1,oldY1,oldX2,oldY2);
    }
}



