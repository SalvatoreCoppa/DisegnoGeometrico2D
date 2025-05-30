package group12ahsoftwarearchitecturedesign.Manager;

import group12ahsoftwarearchitecturedesign.Command.AddShapeCommand;
import group12ahsoftwarearchitecturedesign.CommandHistory;
import group12ahsoftwarearchitecturedesign.Creator.ShapeCreator;
import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.Strategy.DrawingStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.TextStrategy;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;

import java.util.Optional;

public class DrawingManager {

    private DrawingStrategy strategy;
    private ShapeCreator shapeCreator;
    private Node preview;

    private final AnchorPane anchorPane;
    private final DrawingModel model;
    private final CommandHistory commandHistory;

    public DrawingManager(AnchorPane anchorPane, DrawingModel model, CommandHistory commandHistory) {
        this.anchorPane = anchorPane;
        this.model = model;
        this.commandHistory = commandHistory;
    }

    public void setDrawingStrategy(DrawingStrategy strategy, ShapeCreator creator) {
        this.strategy = strategy;
        this.shapeCreator = creator;
    }

    public DrawingStrategy getStrategy() {
        return strategy;
    }

    public void setupDrawingListener() {
        anchorPane.setOnMousePressed(event -> {
            if (event.getButton() == MouseButton.PRIMARY && strategy != null) {
                strategy.onMousePressed(event.getX(), event.getY());
                preview = strategy.getPreviewShape();
                if (preview != null && !anchorPane.getChildren().contains(preview)) {
                    anchorPane.getChildren().add(preview);
                }
            }
        });

        anchorPane.setOnMouseDragged(event -> {
            if (event.getButton() == MouseButton.PRIMARY && strategy != null) {
                strategy.onMouseDragged(event.getX(), event.getY());
            }
        });

        anchorPane.setOnMouseReleased(event -> {
            if (event.getButton() == MouseButton.PRIMARY && strategy != null) {
                if (preview != null) {
                    anchorPane.getChildren().remove(preview);
                    preview = null;
                }

                strategy.onMouseReleased(event.getX(), event.getY(), Color.BLACK, Color.TRANSPARENT)
                        .ifPresent(shape -> {
                            AddShapeCommand command = new AddShapeCommand(model, shape);
                            command.execute();
                            commandHistory.push(command);
                        });
            }
        });
    }

    public void handleMouseReleased(double x, double y, Color colorOutline, Color colorFill) {
        if (strategy == null) return;

        if (!(strategy instanceof TextStrategy) && preview != null) {
            anchorPane.getChildren().remove(preview);
            preview = null;
        }

        if (preview != null) {
            anchorPane.getChildren().remove(preview); // rimuove il nodo grigio
            preview = null;

        Optional<ShapeInterface> result = strategy.onMouseReleased(x, y, colorOutline, colorFill);
        result.ifPresent(shape -> {
            AddShapeCommand command = new AddShapeCommand(model, shape);
            command.execute();
            commandHistory.push(command);
        });
    }
}
}
