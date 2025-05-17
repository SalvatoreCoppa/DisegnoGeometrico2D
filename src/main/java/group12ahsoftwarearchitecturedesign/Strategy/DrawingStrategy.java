package group12ahsoftwarearchitecturedesign.Strategy;

import javafx.scene.paint.Color;

public interface DrawingStrategy {
    void handleClick(double x, double y);

    void reset();

    void setStrokeColor(Color strokeColor);

    void setFillColor(Color fillColor);
}
