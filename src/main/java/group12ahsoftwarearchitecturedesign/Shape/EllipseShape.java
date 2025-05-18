package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;

import java.util.HashMap;
import java.util.Map;

public class EllipseShape extends AbstractShape implements ShapeInterface, SerializableShape {
    private double centerX;
    private double centerY;
    private double radiusX;
    private double radiusY;
    private Ellipse ellipse;

    public EllipseShape(double centerX, double centerY, double radiusX, double radiusY, Color strokeColor, Color fillColor) {
        super(strokeColor, fillColor);
        this.centerX = centerX;
        this.centerY = centerY;
        this.radiusX = radiusX;
        this.radiusY = radiusY;
    }

    public double getCenterX() {
        return centerX;
    }

    public void setCenterX(double centerX) {
        this.centerX = centerX;
    }

    public double getCenterY() {
        return centerY;
    }

    public void setCenterY(double centerY) {
        this.centerY = centerY;
    }

    public double getRadiusX() {
        return radiusX;
    }

    public void setRadiusX(double radiusX) {
        this.radiusX = radiusX;
    }

    public double getRadiusY() {
        return radiusY;
    }

    public void setRadiusY(double radiusY) {
        this.radiusY = radiusY;
    }

    public Map<String, Object> toSerializableMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("type", "Ellipse");
        map.put("centerX", getCenterX());
        map.put("centerY", getCenterY());
        map.put("radiusX", getRadiusX());
        map.put("radiusY", getRadiusY());

        if (getStrokeColor() != null) {
            map.put("strokeColor", getStrokeColor().toString());
        } else {
            map.put("strokeColor", "none");
        }

        if (getFillColor() != null) {
            map.put("fillColor", getFillColor().toString());
        } else {
            map.put("fillColor", "none");
        }
        return map;
    }

    @Override
    public Node getNode() {
        if (ellipse == null) {
            ellipse = new Ellipse(centerX, centerY, radiusX, radiusY);
            this.ellipse.setStroke(getStrokeColor());
            this.ellipse.setFill(getFillColor());
        }
        return this.ellipse;
    }
}
