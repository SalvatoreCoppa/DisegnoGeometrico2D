package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.HashMap;
import java.util.Map;

public class RectShape extends AbstractShape implements ShapeInterface, SerializableShape {
    private double x;
    private double y;
    private double width;
    private double height;
    private Rectangle rect;

    public RectShape(double x, double y, double width, double height, Color strokeColor, Color fillColor) {
        super(strokeColor, fillColor);
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    @Override
    public Node getNode() {
        if (rect == null) {
            rect = new Rectangle(x, y, width, height);
            this.rect.setStroke(getStrokeColor());
            this.rect.setFill(getFillColor());
        }
        return this.rect;
    }
    public Map<String, Object> toSerializableMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("type", "Rectangle");
        map.put("X", getX());
        map.put("Y", getY());
        map.put("width", getWidth() );
        map.put("height", getHeight());
        map.put("strokeColor", getStrokeColor().toString());
        map.put("fillColor", getFillColor().toString());

        return map;
    }

}
