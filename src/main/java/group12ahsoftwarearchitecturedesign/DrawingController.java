package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.*;
import group12ahsoftwarearchitecturedesign.Creator.EllipseCreator;
import group12ahsoftwarearchitecturedesign.Creator.LineCreator;
import group12ahsoftwarearchitecturedesign.Creator.RectCreator;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.Strategy.DrawingStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.EllipseStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.LineStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.RectStrategy;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Paint;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller principale per la gestione dell'applicazione di disegno.
 * <p>Responsabile di:
 * <ul>
 *     <li>Gestire le interazioni utente (mouse, colori, pulsanti)</li>
 *     <li>Applicare le strategie di disegno per figure geometriche</li>
 *     <li>Invocare i comandi del pattern Command (aggiunta, salvataggio, undo)</li>
 *     <li>Gestire il modello (DrawingModel) e aggiornare la vista</li>
 * </ul>
 * </p>
 */
public class DrawingController implements Initializable {
    private Node selectedShape = null;
    private final CommandHistory commandHistory = new CommandHistory();
    @FXML
    private MenuButton menuShapes;
    @FXML
    private ColorPicker colorPickerFill;
    @FXML
    private ColorPicker colorPickerOutline;
    @FXML
    private AnchorPane anchorPane;
    @FXML
    private Label shapesLabel;

    private DrawingModel model;
    private DrawingStrategy strategy;

    private double offsetX, offsetY;

    public CommandHistory getCommandHistory() {
        return commandHistory;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        model = new DrawingModel();
        strategy = null;
        setupModelListener();
        setupMouseHandlers();
    }

    private void setupMouseHandlers() {
        anchorPane.setOnMousePressed(event -> {
            if (strategy != null && event.getButton() == MouseButton.PRIMARY) {
                Node target = event.getPickResult().getIntersectedNode();
                if (target != anchorPane) return;

                strategy.onMousePressed(event.getX(), event.getY());
                Node preview = strategy.getPreviewShape();
                if (preview != null && !anchorPane.getChildren().contains(preview)) {
                    anchorPane.getChildren().add(preview);
                }
            }
        });

        anchorPane.setOnMouseDragged(event -> {
            if (strategy != null && event.getButton() == MouseButton.PRIMARY) {
                strategy.onMouseDragged(event.getX(), event.getY());
            }
        });

        anchorPane.setOnMouseReleased(event -> {
            if (strategy != null && event.getButton() == MouseButton.PRIMARY) {
                Node preview = strategy.getPreviewShape();
                if (preview != null) {
                    anchorPane.getChildren().remove(preview);
                }

                strategy.onMouseReleased(event.getX(), event.getY(), colorPickerOutline.getValue(), colorPickerFill.getValue()).ifPresent(shape -> {
                    DrawingCommand addCommand = new AddShapeCommand(model, shape);
                    addCommand.execute();
                    commandHistory.push(addCommand);
                });
            }
        });
    }
    /**
     * Imposta le funzionalità interattive per una forma {@link Node} selezionata all'interno della scena.
     * Fornisce un menu contestuale con le opzioni per:
     * <ul>
     *     <li>Cancellare la forma</li>
     *     <li>Cambiare il colore del contorno</li>
     *     <li>Cambiare il colore del riempimento</li>
     * </ul>
     * Inoltre abilita la selezione, trascinamento e rilascio per spostare la forma. Ogni modifica
     * è incapsulata in un comando per supportare l'annullamento tramite una pila cronologica.
     *
     * @param shape Il nodo della forma selezionata a cui applicare il comportamento interattivo.
     */
    private void ShapeSelection(Node shape) {
        ContextMenu contextMenu = new ContextMenu();

        ImageView deleteIcon = new ImageView(new Image(getClass().getResourceAsStream("/img/delete.png")));
        deleteIcon.setFitWidth(16);
        deleteIcon.setFitHeight(16);

        ImageView strokeColorIcon = new ImageView(new Image(getClass().getResourceAsStream("/img/bordercolor.png")));
        strokeColorIcon.setFitWidth(16);
        strokeColorIcon.setFitHeight(16);

        ImageView fillColorIcon = new ImageView(new Image(getClass().getResourceAsStream("/img/bucket.png")));
        fillColorIcon.setFitWidth(16);
        fillColorIcon.setFitHeight(16);

        MenuItem deleteItem = new MenuItem("Cancella forma", deleteIcon);
        deleteItem.setOnAction(e -> {
            if (selectedShape != null) {
                var shapeObj = model.getShapes().stream()
                        .filter(s -> s.getNode() == selectedShape)
                        .findFirst()
                        .orElse(null);
                if (shapeObj != null) {
                    DrawingCommand cmd = new DeleteShapeCommand(model, shapeObj);
                    cmd.execute();
                    commandHistory.push(cmd);
                    selectedShape = null;
                }
            }
        });

        MenuItem changeStrokeColor = new MenuItem("Cambia colore contorno", strokeColorIcon);
        changeStrokeColor.setOnAction(e -> {
            if (selectedShape != null) {
                var shapeObj = model.getShapes().stream()
                        .filter(s -> s.getNode() == selectedShape)
                        .findFirst()
                        .orElse(null);
                if (shapeObj != null) {
                    Color newColor = colorPickerOutline.getValue();
                    DrawingCommand cmd = new ChangeStrokeColorCommand(model, shapeObj, newColor);
                    cmd.execute();
                    commandHistory.push(cmd);

                    if (selectedShape instanceof javafx.scene.shape.Shape s) {
                        s.setStroke(newColor);
                        s.getStrokeDashArray().clear();
                    }
                }
            }
        });

        MenuItem changeFillColor = new MenuItem("Cambia colore riempimento", fillColorIcon);
        changeFillColor.setOnAction(e -> {
            if (selectedShape != null) {
                var shapeObj = model.getShapes().stream()
                        .filter(s -> s.getNode() == selectedShape)
                        .findFirst()
                        .orElse(null);
                if (shapeObj != null) {
                    Color newColor = colorPickerFill.getValue();
                    DrawingCommand cmd = new ChangeFillColorCommand(model, shapeObj, newColor);
                    cmd.execute();
                    commandHistory.push(cmd);

                    if (selectedShape instanceof javafx.scene.shape.Shape s) {
                        s.setFill(newColor);
                        s.getStrokeDashArray().clear();
                    }
                }
            }
        });

        contextMenu.getItems().addAll(deleteItem, changeStrokeColor, changeFillColor);

        shape.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.SECONDARY) {
                selectedShape = shape;
                for (Node node : anchorPane.getChildren()) {
                    node.setStyle("");
                }
                if (shape instanceof javafx.scene.shape.Shape s) {
                    Paint strokePaint = s.getStroke();
                    String strokeColor = "#000000"; // fallback nero se null

                    if (strokePaint instanceof Color color) {
                        strokeColor = String.format("#%02x%02x%02x",
                                (int) (color.getRed() * 255),
                                (int) (color.getGreen() * 255),
                                (int) (color.getBlue() * 255));
                    }

                    shape.setStyle("-fx-stroke: " + strokeColor + "; -fx-stroke-width: 2; -fx-stroke-dash-array: 4 4;");
                }

                if (shape instanceof javafx.scene.shape.Line) {
                    changeFillColor.setDisable(true);
                }
                contextMenu.show(shape, event.getScreenX(), event.getScreenY());
            } else {
                contextMenu.hide();
            }
        });

        final double[] lastMouseX = new double[1];
        final double[] lastMouseY = new double[1];

        shape.setOnMousePressed(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                lastMouseX[0] = event.getSceneX();
                lastMouseY[0] = event.getSceneY();
                strategy = null;
                shapesLabel.setText("Shapes");
            }
        });

        shape.setOnMouseDragged(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                double deltaX = event.getSceneX() - lastMouseX[0];
                double deltaY = event.getSceneY() - lastMouseY[0];

                shape.setTranslateX(shape.getTranslateX() + deltaX);
                shape.setTranslateY(shape.getTranslateY() + deltaY);

                lastMouseX[0] = event.getSceneX();
                lastMouseY[0] = event.getSceneY();
            }
        });

        anchorPane.setOnMouseClicked(event -> {
            if (selectedShape != null) {
                boolean clickInsideSelectedShape = event.getTarget() == selectedShape
                        || (selectedShape instanceof Parent parent && parent.getChildrenUnmodifiable().contains(event.getTarget()));
                if (event.getButton() == MouseButton.PRIMARY) {
                    selectedShape.setStyle("");
                    selectedShape = null;
                    contextMenu.hide();
                } else if (event.getButton() == MouseButton.SECONDARY) {

                    if (!clickInsideSelectedShape) {
                        selectedShape.setStyle("");
                        selectedShape = null;
                        contextMenu.hide();
                    }
                }
            }
        });



        shape.setOnMouseReleased(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                double totalDeltaX = shape.getTranslateX();
                double totalDeltaY = shape.getTranslateY();

                if (totalDeltaX != 0 || totalDeltaY != 0) {
                    var shapeObj = model.getShapes().stream()
                            .filter(s -> s.getNode() == shape)
                            .findFirst()
                            .orElse(null);

                    if (shapeObj != null) {
                        DrawingCommand moveCommand = new MoveShapeCommand(model, shapeObj, totalDeltaX, totalDeltaY);
                        moveCommand.execute();
                        commandHistory.push(moveCommand);
                    }

                    // Reset translate to 0 and apply permanent move to layoutX/Y (optional)
                    shape.setTranslateX(0);
                    shape.setTranslateY(0);
                }
            }
        });
    }


    private void setupModelListener() {
        model.getShapes().addListener((ListChangeListener<ShapeInterface>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (ShapeInterface shape : change.getAddedSubList()) {
                        ShapeSelection(shape.getNode());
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

    private void setStrategy(DrawingStrategy newStrategy) {
        this.strategy = newStrategy;
    }

    public AnchorPane getAnchorPane() {
        return anchorPane;
    }

    @FXML
    public void createNewLine() {
        shapesLabel.setText("Line");
        setStrategy(new LineStrategy(new LineCreator()));
    }

    @FXML
    public void createNewRectangle() {
        shapesLabel.setText("Rectangle");
        setStrategy(new RectStrategy(new RectCreator()));
    }

    @FXML
    public void createNewEllipse() {
        shapesLabel.setText("Ellipse");
        setStrategy(new EllipseStrategy(new EllipseCreator()));
    }

    public void saveDrawingToFile(FileChooser fileChooser) {
        if (!anchorPane.getChildren().isEmpty()) {
            fileChooser.setTitle("Salva disegno");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File JSON", "*.json"));
            File file = fileChooser.showSaveDialog(anchorPane.getScene().getWindow());

            if (file != null) {
                DrawingCommand saveCommand = new SaveCommand(model.getShapes(), file);
                saveCommand.execute();
            }
        }
    }

    @FXML
    public void saveDrawingToFile() {
        saveDrawingToFile(new FileChooser());
    }

    @FXML
    public void newFile() {
        if (!anchorPane.getChildren().isEmpty()) {
            var alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Conferma");
            alert.setHeaderText("Vuoi salvare il disegno corrente prima di creare un nuovo file?");
            alert.setContentText("Scegli un'opzione:");

            var buttonTypeSave = new ButtonType("Salva");
            var buttonTypeDontSave = new ButtonType("Non salvare");
            var buttonTypeCancel = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);

            alert.getButtonTypes().setAll(buttonTypeSave, buttonTypeDontSave, buttonTypeCancel);
            Optional<ButtonType> result = alert.showAndWait();

            if (result.isPresent()) {
                if (result.get() == buttonTypeSave) {
                    saveDrawingToFile();
                    anchorPane.getChildren().clear();
                } else if (result.get() == buttonTypeDontSave) {
                    anchorPane.getChildren().clear();
                }
            }
        } else {
            DrawingCommand newCommand = new NewDrawingCommand(model);
            newCommand.execute();
        }
    }

    @FXML
    public void openDrawingFromFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Apri File Disegno");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files", "*.json"));

        File selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile == null) {
            showAlert(Alert.AlertType.ERROR, "Errore", "Nessun file selezionato.");
            return;
        }

        if (!selectedFile.getName().toLowerCase().endsWith(".json")) {
            showAlert(Alert.AlertType.ERROR, "Errore", "È possibile aprire solo file .json.");
            return;
        }

        DrawingCommand openCommand = new LoadDrawingCommand(selectedFile, model.getShapes());
        openCommand.execute();
    }

    @FXML
    public void undoAction() {
        DrawingCommand undoCmd = new UndoCommand(commandHistory);
        undoCmd.execute();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}