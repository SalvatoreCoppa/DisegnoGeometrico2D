package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

public interface ShapeCreator {
    public ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor);
}
