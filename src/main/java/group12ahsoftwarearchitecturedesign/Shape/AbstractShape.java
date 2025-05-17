package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;

public abstract class AbstractShape implements ShapeInterface {
    private Color strokeColor;
    private Color fillColor;

    protected AbstractShape(Color strokeColor, Color fillColor) {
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
    public abstract Node getNode();
}
