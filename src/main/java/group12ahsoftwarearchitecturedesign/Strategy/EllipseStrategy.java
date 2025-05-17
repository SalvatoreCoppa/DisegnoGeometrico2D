package group12ahsoftwarearchitecturedesign.Strategy;

import group12ahsoftwarearchitecturedesign.Creator.ShapeCreator;
import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

public class EllipseStrategy implements DrawingStrategy {
    private static final double RADIUS_X = 50;
    private static final double RADIUS_Y = 30;
    private final DrawingModel model;
    private final ShapeCreator creator;
    private Color strokeColor;
    private Color fillColor;

    public EllipseStrategy(DrawingModel model, ShapeCreator creator) {
        this.model = model;
        this.creator = creator;
    }

    @Override
    public void setStrokeColor(Color strokeColor) {
        this.strokeColor = strokeColor;
    }

    @Override
    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
    }

    @Override
    public void handleClick(double x, double y) {
        ShapeInterface shape = creator.createShape(x, y, RADIUS_X, RADIUS_Y, strokeColor, fillColor);
        model.addShape(shape);
    }

    @Override
    public void reset() {

    }
}

