package group12ahsoftwarearchitecturedesign;

import javafx.scene.paint.Color;

public interface ShapeCreator {
    public ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor);
}
