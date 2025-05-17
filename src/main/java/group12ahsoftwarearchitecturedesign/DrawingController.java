package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Creator.EllipseCreator;
import group12ahsoftwarearchitecturedesign.Creator.LineCreator;
import group12ahsoftwarearchitecturedesign.Creator.RectCreator;
import group12ahsoftwarearchitecturedesign.Creator.ShapeCreator;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.Strategy.DrawingStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.EllipseStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.LineStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.RectStrategy;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.MenuButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;
import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;


public class DrawingController implements Initializable {

    @FXML
    private MenuButton menuShapes;

    @FXML
    private ColorPicker colorPickerFill;

    @FXML
    private ColorPicker colorPickerOutline;

    @FXML
    private AnchorPane anchorPane;

    private DrawingModel model;
    private DrawingStrategy strategy;
    protected ShapeCreator creator;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        model = new DrawingModel();
        creator = null;
        strategy = null;

        setupModelListener();
        setupSceneClickReset();
        setupColorPickers();
    }

    private void setupModelListener() {
        model.getShapes().addListener((ListChangeListener<ShapeInterface>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (ShapeInterface shape : change.getAddedSubList()) {
                        anchorPane.getChildren().add(shape.getNode());
                    }
                }
                if (change.wasRemoved()) {
                    for (ShapeInterface shape : change.getRemoved()) {
                        anchorPane.getChildren().remove(shape.getNode());
                    }
                }
            }
        });
    }

    private void setupSceneClickReset() {
        anchorPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                    if (!anchorPane.localToScene(anchorPane.getBoundsInLocal())
                            .contains(event.getSceneX(), event.getSceneY())) {
                        if (strategy != null) {
                            strategy.reset();
                        }
                    }
                });
            }
        });
    }

    private void setupColorPickers() {
        colorPickerOutline.setOnAction(e -> {
            if (strategy != null) {
                strategy.setStrokeColor(colorPickerOutline.getValue());
            }
        });

        colorPickerFill.setOnAction(e -> {
            if (strategy != null) {
                strategy.setFillColor(colorPickerFill.getValue());
            }
        });
    }

    private void setStrategy(DrawingStrategy newStrategy) {
        if (this.strategy != null) {
            System.out.println(">> Reset della strategy precedente");
            this.strategy.reset();
        }
        this.strategy = newStrategy;
        System.out.println(">> Nuova strategy impostata: " + strategy.getClass().getSimpleName());
        updateStrategyColors();
    }

    public AnchorPane getAnchorPane() {
        return anchorPane;
    }

    @FXML
    public void createNewLine() {
        DrawingStrategy newStrategy = new LineStrategy(model, new LineCreator());
        setStrategy(newStrategy);
    }

    @FXML
    public void createNewRectangle() {
        DrawingStrategy newStrategy = new RectStrategy(model, new RectCreator());
        setStrategy(newStrategy);
    }

    @FXML
    public void createNewEllipse() {
        DrawingStrategy newStrategy = new EllipseStrategy(model, new EllipseCreator());
        setStrategy(newStrategy);
    }

    private void updateStrategyColors() {
        strategy.setStrokeColor(colorPickerOutline.getValue());
        strategy.setFillColor(colorPickerFill.getValue());
    }

    @FXML
    private void drawingSelected(MouseEvent event) {
        strategy.handleClick(event.getX(), event.getY());
    }

}
