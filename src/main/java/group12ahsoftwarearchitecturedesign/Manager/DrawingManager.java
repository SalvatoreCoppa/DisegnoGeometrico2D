package group12ahsoftwarearchitecturedesign.Manager;

import group12ahsoftwarearchitecturedesign.Command.AddShapeCommand;
import group12ahsoftwarearchitecturedesign.CommandHistory;
import group12ahsoftwarearchitecturedesign.Creator.ShapeCreator;
import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.Strategy.DrawingStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.PolygonStrategy;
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
            if (strategy != null && !(strategy instanceof PolygonStrategy)) {
                if (event.getButton() == MouseButton.PRIMARY) {
                    strategy.onMousePressed(event.getX(), event.getY());
                    preview = strategy.getPreviewShape();
                    if (preview != null && !anchorPane.getChildren().contains(preview)) {
                        anchorPane.getChildren().add(preview);
                    }
                }
            }
        });

        anchorPane.setOnMouseDragged(event -> {
            if (strategy != null && !(strategy instanceof PolygonStrategy)) {
                if (event.getButton() == MouseButton.PRIMARY) {
                    strategy.onMouseDragged(event.getX(), event.getY());
                }
            }
        });

        anchorPane.setOnMouseReleased(event -> {
            if (strategy != null) {
                if (strategy instanceof PolygonStrategy) {
                    // Gestione speciale per i poligoni
                    handlePolygonClick(event.getX(), event.getY(), event.getButton());
                } else {
                    // Gestione normale per altre forme
                    if (event.getButton() == MouseButton.PRIMARY) {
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
                }
            }
        });
    }

    private void handlePolygonClick(double x, double y, MouseButton button) {
        PolygonStrategy polygonStrategy = (PolygonStrategy) strategy;

        // Gestisce il click del poligono (sia sinistro che destro)
        Optional<ShapeInterface> result = polygonStrategy.handleMouseClick(x, y, button, Color.BLACK, Color.TRANSPARENT);

        // Gestisce l'anteprima
        Node currentPreview = polygonStrategy.getPreviewShape();
        if (currentPreview != null && !anchorPane.getChildren().contains(currentPreview)) {
            anchorPane.getChildren().add(currentPreview);
        }

        // Se il poligono è completato, aggiungilo al modello
        if (result.isPresent()) {
            // Rimuovi l'anteprima se presente
            if (currentPreview != null) {
                anchorPane.getChildren().remove(currentPreview);
            }

            AddShapeCommand command = new AddShapeCommand(model, result.get());
            command.execute();
            commandHistory.push(command);
        }
    }

    public void handleMouseReleased(double x, double y, Color colorOutline, Color colorFill) {
        if (strategy == null) return;

        if (strategy instanceof PolygonStrategy) {
            // Per i poligoni, usa il metodo speciale
            handlePolygonClick(x, y, MouseButton.PRIMARY);
        } else {
            // Per altre forme
            if (!(strategy instanceof TextStrategy) && preview != null) {
                anchorPane.getChildren().remove(preview);
                preview = null;
            }

            Optional<ShapeInterface> result = strategy.onMouseReleased(x, y, colorOutline, colorFill);
            result.ifPresent(shape -> {
                AddShapeCommand command = new AddShapeCommand(model, shape);
                command.execute();
                commandHistory.push(command);
            });
        }
    }
}