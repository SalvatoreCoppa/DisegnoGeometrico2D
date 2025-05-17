package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.LineShape;
import javafx.scene.paint.Color;

public class LineCreator implements ShapeCreator{

    public ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor) {
        return new LineShape(x1, y1, x2, y2, strokeColor);
    }
    
}