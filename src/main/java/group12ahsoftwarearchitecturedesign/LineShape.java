package group12ahsoftwarearchitecturedesign;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

public class LineShape extends Line implements ShapeInterface {

    protected double x1;
    protected double x2;
    protected double y1;
    protected double y2;
    protected Color strokeColor;


    public LineShape(double x1, double y1, double x2, double y2, Color strokeColor) {
        this.x1 = x1;
        this.x2 = y1;
        this.y1 = x2;
        this.y2 = y2;
        this.strokeColor = strokeColor;
    }

    public double getX1() {
        return x1;
    }

    public void setX1(double x1) {
        this.x1 = x1;
    }

    public double getX2() {
        return x2;
    }

    public void setX2(double x2) {
        this.x2 = x2;
    }

    public double getY1() {
        return y1;
    }

    public void setY1(double y1) {
        this.y1 = y1;
    }

    public double getY2() {
        return y2;
    }

    public void setY2(double y2) {
        this.y2 = y2;
    }

    public Color getStrokeColor() {
        return strokeColor;
    }

    public void setStrokeColor(Color strokeColor) {
        this.strokeColor = strokeColor;
    }


    @Override
    public void draw(GraphicsContext gc) {

    }
}