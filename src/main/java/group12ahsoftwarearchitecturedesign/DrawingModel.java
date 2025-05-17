package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DrawingModel {
    private final ObservableList<ShapeInterface> shapes;

    public DrawingModel() {
        this.shapes = FXCollections.observableArrayList();
    }

    public void addShape(ShapeInterface shape) {
        shapes.add(shape);
    }

    public ObservableList<ShapeInterface> getShapes() {
        return shapes;
    }

    public void clear() {
        shapes.clear();
    }
}
