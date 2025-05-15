package group12ahsoftwarearchitecturedesign;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class RectShape extends Rectangle implements ShapeInterface {

    protected double x;
    protected double y;
    protected double width;
    protected double height;
    protected Color strokeColor;
    protected Color fillColor;

    public RectShape(double x, double y, double width, double height, Color strokeColor, Color fillColor) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.strokeColor = strokeColor;
        this.fillColor = fillColor;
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
