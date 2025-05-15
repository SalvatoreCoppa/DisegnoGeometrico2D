package group12ahsoftwarearchitecturedesign;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;

public class EllipseShape extends Ellipse implements ShapeInterface {


    protected double centerX;
    protected double centerY;
    protected double radiusX;
    protected double radiusY;
    protected Color strokeColor;
    protected Color fillColor;

    public EllipseShape(double centerX, double centerY, double radiusX, double radiusY, Color strokeColor, Color fillColor) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.radiusX = radiusX;
        this.radiusY = radiusY;
    }

    public Color getStrokeColor() {
        return strokeColor;
    }

    public void setStrokeColor(Color strokeColor) {
        this.strokeColor = strokeColor;
    }

    public Color getFillColor() {
        return fillColor;
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
    }

    @Override
    public void draw(GraphicsContext gc) {

    }

}