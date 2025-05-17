package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.EllipseShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

public class EllipseCreator implements ShapeCreator{


    @Override
    public ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor){
        return new EllipseShape(x1, y1, x2, y2, strokeColor, fillColor);
    }
    
}
