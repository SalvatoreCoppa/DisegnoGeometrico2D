package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.*;
import group12ahsoftwarearchitecturedesign.Creator.*;
import group12ahsoftwarearchitecturedesign.Manager.*;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.Shape.TextShape;
import group12ahsoftwarearchitecturedesign.Strategy.*;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.UnaryOperator;

public class DrawingController implements Initializable {

    private final CommandHistory commandHistory = new CommandHistory();
    private final int MIN_TEXT_SIZE = 8;
    private final int MAX_TEXT_SIZE = 72;
    private FileOperationManager fileOperationManager;
    private DrawingModel model;
    private TextCreator textCreator;
    private int currentTextSize = 16;
    private boolean isGridOn = false;
    private Image gridOnIcon;
    private Image gridOffIcon;
    private DrawingManager drawingManager;
    private SelectionManager selectionManager;
    private ResizeManager resizeManager;
    private GridZoomManager gridZoomManager;

    @FXML
    private Button rotateArrowButton;
    @FXML
    private ColorPicker colorPickerFill;
    @FXML
    private ColorPicker colorPickerOutline;
    @FXML
    private AnchorPane anchorPane;
    @FXML
    private Label shapesLabel;
    @FXML
    private TextField textInputField;
    @FXML
    private Label rotateLabel;
    @FXML
    private TextField rotateInputField;
    @FXML
    private Button plusTextSizeButton;
    @FXML
    private Button minusTextSizeButton;
    @FXML
    private Label textSizeLabel;
    @FXML
    private Button gridButton;
    @FXML
    private ImageView gridImageView;
    @FXML
    private MenuButton menuShapes;
    @FXML
    private Slider gridSlider;
    @FXML
    private Button horizontalFlipButton;
    @FXML
    private Label horizontalFlipLabel;
    @FXML
    private Button verticalFlipButton;
    @FXML
    private Label verticalFlipLabel;
    @FXML
    private Button rotateButton;
    @FXML
    private Slider zoomSlider;
    @FXML
    private ScrollPane scrollPane;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        model = new DrawingModel();
        drawingManager = new DrawingManager(anchorPane, model, commandHistory);
        selectionManager = new SelectionManager(anchorPane, model, drawingManager, commandHistory);
        fileOperationManager = new FileOperationManager(model);
        resizeManager = new ResizeManager(anchorPane, commandHistory, selectionManager);
        textCreator = new TextCreator();
        gridZoomManager = new GridZoomManager(anchorPane, scrollPane, gridSlider, zoomSlider, model);
        drawingManager.setupDrawingListener();
        selectionManager.setupContextMenuHandler();
        setupTextControls();

        gridOnIcon = new Image(getClass().getResource("/img/gridon.png").toExternalForm());
        gridOffIcon = new Image(getClass().getResource("/img/gridoff.png").toExternalForm());

        gridImageView.setImage(gridOffIcon);
        gridSlider.setVisible(false);
        gridSlider.setMin(3.0);
        gridSlider.setMax(15.0);
        zoomSlider.setMin(1.0);
        zoomSlider.setMax(2.0);
        zoomSlider.setValue(1.0);

        gridButton.setOnAction(event -> toggleGrid());

        menuShapes.showingProperty().addListener((obs, wasShowing, isNowShowing) -> {
            if (isNowShowing) {
                selectionManager.setSelectedShape(null);
            }
        });

        rotateArrowButton.setVisible(false);
        rotateArrowButton.setManaged(false);


        textInputField.textProperty().addListener((obs, oldText, newText) -> {
            textCreator.setContent(newText);
        });
        toggleTextControls(false);

        toggleFlipControls(false);

        selectionManager.selectedShapeProperty().addListener((obs, oldVal, newVal) -> {
            toggleFlipControls(newVal != null);
            toggleTextControls(newVal instanceof TextShape);
            rotateInputField.setText("");
        });

        anchorPane.setOnMouseReleased(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                drawingManager.handleMouseReleased(
                        event.getX(),
                        event.getY(),
                        colorPickerOutline.getValue(),
                        colorPickerFill.getValue()
                );

                if (drawingManager.getStrategy() instanceof TextStrategy) {
                    textInputField.clear();
                    textCreator.setContent("");
                }
            }
        });

        anchorPane.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                Node clickedNode = e.getPickResult().getIntersectedNode();

                boolean clickedOutsideAnyShape = model.getShapes().stream()
                        .noneMatch(s -> s.getNode() == clickedNode);

                if (clickedOutsideAnyShape) {
                    selectionManager.setSelectedShape(null);
                }
            }
        });

        rotateInputField.setTextFormatter(createAngleFormatter());
        rotateInputField.setOnKeyReleased(this::onRotateAngleChanged);


        selectionManager.setupContextMenuHandler();
        selectionManager.setResizeManager(resizeManager);
        setupModelListener();
        setupPolygonRightClickHandler();
        configureScrollPane();
    }

    private TextFormatter<String> createAngleFormatter() {
        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();
            if (newText.isEmpty() || newText.equals("-")) return change;
            try {
                double value = Double.parseDouble(newText);
                if (value >= -360 && value <= 360) return change;
            } catch (NumberFormatException e) {
                return null;
            }
            return null;
        };
        return new TextFormatter<>(filter);
    }

    private void configureScrollPane() {
        double canvasWidth = 2000;
        double canvasHeight = 2000;

        anchorPane.setPrefWidth(canvasWidth);
        anchorPane.setPrefHeight(canvasHeight);
        anchorPane.setMinWidth(canvasWidth);
        anchorPane.setMinHeight(canvasHeight);

        Platform.runLater(() -> {

            double hValue = 0.5;
            double vValue = 0.5;

            scrollPane.setHvalue(hValue);
            scrollPane.setVvalue(vValue);
        });

        anchorPane.setStyle("-fx-background-color: white; -fx-border-color: lightgray;");
    }

    public CommandHistory getCommandHistory() {
        return commandHistory;
    }

    public AnchorPane getAnchorPane() {
        return anchorPane;
    }

    @FXML
    public void createNewLine() {
        shapesLabel.setText("Line");
        drawingManager.setDrawingStrategy(new LineStrategy(new LineCreator()));
        toggleTextControls(false);
    }

    @FXML
    public void createNewRectangle() {
        shapesLabel.setText("Rectangle");
        drawingManager.setDrawingStrategy(new RectStrategy(new RectCreator()));
        toggleTextControls(false);
    }

    @FXML
    public void createNewEllipse() {
        shapesLabel.setText("Ellipse");
        drawingManager.setDrawingStrategy(new EllipseStrategy(new EllipseCreator()));
        toggleTextControls(false);
    }

    @FXML
    public void createNewText() {
        shapesLabel.setText("Text");

        textInputField.clear();


        textCreator.setContent(textInputField.getText());
        textCreator.setFontSize(currentTextSize);

        drawingManager.setDrawingStrategy(new TextStrategy(textCreator));
        toggleTextControls(true);
    }

    @FXML
    public void createNewPolygon() {
        shapesLabel.setText("Polygon");
        textInputField.clear();
        drawingManager.setDrawingStrategy(new PolygonStrategy(new PolygonCreator()));
        toggleTextControls(false);
    }

    @FXML
    public void activateSelectionMode() {
        shapesLabel.setText("Shapes");
        drawingManager.setDrawingStrategy(null);
        selectionManager.removeSelectionRectangle();
        toggleTextControls(false);
    }

    private void setupModelListener() {
        model.getShapes().addListener((ListChangeListener<ShapeInterface>) change -> {
            while (change.next()) {
                anchorPane.getChildren().setAll(
                        model.getShapes().stream().map(ShapeInterface::getNode).toList()
                );
            }
            if (gridZoomManager != null && gridZoomManager.getGridPane() != null) {
                if (!anchorPane.getChildren().contains(gridZoomManager.getGridPane())) {
                    anchorPane.getChildren().add(0, gridZoomManager.getGridPane());
                } else {
                    gridZoomManager.getGridPane().toBack();
                }
            }
            for (ShapeInterface shape : model.getShapes()) {
                selectionManager.configureShapeSelection(shape.getNode());
            }
        });

    }

    @FXML
    public void saveDrawingToFile() {
        boolean success = fileOperationManager.saveDrawingToFile(anchorPane.getScene().getWindow());
        if (!success) {
            showAlert(Alert.AlertType.ERROR, "Errore", "Nessuna forma da salvare o salvataggio annullato.");
        }
    }

    @FXML
    public void newFile() {
        if (!model.getShapes().isEmpty()) {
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
                    boolean saved = fileOperationManager.saveDrawingToFile(anchorPane.getScene().getWindow());
                    if (saved) {
                        resetCanvas();
                    }
                } else if (result.get() == buttonTypeDontSave) {
                    resetCanvas();
                }
            }
        } else {
            resetCanvas();
        }
    }

    @FXML
    public void openDrawingFromFile() {
        boolean success = fileOperationManager.openDrawingFromFile(anchorPane.getScene().getWindow());
        if (!success) {
            showAlert(Alert.AlertType.ERROR, "Errore", "Seleziona un file valido (.json).");
        }
    }

    @FXML
    public void undoAction() {
        DrawingCommand undoCmd = new UndoCommand(commandHistory);
        undoCmd.execute();

        var selected = selectionManager.getSelectedShape();

        if (selected == null || !model.getShapes().contains(selected)) {
            selectionManager.removeSelectionRectangle();
            selectionManager.setSelectedShape(null);
            rotateInputField.setText("");
        } else {
            selectionManager.updateSelectionRectangle();
            rotateInputField.setText(String.valueOf((int) selected.getRotation()));
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void setupTextControls() {
        textInputField.textProperty().addListener((obs, oldText, newText) -> {
            textCreator.setContent(newText);
            if (drawingManager.getStrategy() instanceof TextStrategy) {
                Node preview = drawingManager.getStrategy().getPreviewShape();
                if (preview instanceof javafx.scene.text.Text) {
                    ((javafx.scene.text.Text) preview).setText(newText);
                }
            }
        });

        plusTextSizeButton.setOnAction(e -> {
            if (currentTextSize < MAX_TEXT_SIZE) {
                currentTextSize++;
                textSizeLabel.setText(String.valueOf(currentTextSize));
                textCreator.setFontSize(currentTextSize);
                if (drawingManager.getStrategy() instanceof TextStrategy) {
                    Node preview = drawingManager.getStrategy().getPreviewShape();
                    if (preview instanceof javafx.scene.text.Text) {
                        ((javafx.scene.text.Text) preview).setFont(javafx.scene.text.Font.font("SansSerif", currentTextSize));
                    }
                }
            }
        });

        minusTextSizeButton.setOnAction(e -> {
            if (currentTextSize > MIN_TEXT_SIZE) {
                currentTextSize--;
                textSizeLabel.setText(String.valueOf(currentTextSize));
                textCreator.setFontSize(currentTextSize);
                if (drawingManager.getStrategy() instanceof TextStrategy) {
                    Node preview = drawingManager.getStrategy().getPreviewShape();
                    if (preview instanceof javafx.scene.text.Text) {
                        ((javafx.scene.text.Text) preview).setFont(javafx.scene.text.Font.font("SansSerif", currentTextSize));
                    }
                }
            }
        });

        textInputField.setText(textCreator.getContent());
        textSizeLabel.setText(String.valueOf(currentTextSize));

        toggleTextControls(false);
    }

    private void toggleTextControls(boolean visible) {
        textInputField.setVisible(visible);
        textInputField.clear();
        plusTextSizeButton.setVisible(visible);
        minusTextSizeButton.setVisible(visible);
        textSizeLabel.setVisible(visible);
    }

    private void toggleGrid() {
        isGridOn = !isGridOn;

        if (isGridOn) {
            gridImageView.setImage(gridOnIcon);
            gridSlider.setVisible(true);
        } else {
            gridImageView.setImage(gridOffIcon);
            gridSlider.setVisible(false);
        }
        gridZoomManager.toggleGrid(isGridOn);
    }

    @FXML
    private void handleVerticalFlip() {
        ShapeInterface selected = selectionManager.getSelectedShape();
        if (selected != null) {
            DrawingCommand flipCommand = new VerticalFlipCommand(selected);
            flipCommand.execute();
            commandHistory.push(flipCommand);
        } else {
            showAlert(Alert.AlertType.WARNING, "Nessuna forma selezionata", "Seleziona una forma per applicare il flip verticale.");
        }
    }

    @FXML
    private void handleHorizontalFlip() {
        ShapeInterface selected = selectionManager.getSelectedShape();
        if (selected != null) {
            DrawingCommand flipCommand = new HorizontalFlipCommand(selected);
            flipCommand.execute();
            commandHistory.push(flipCommand);
        } else {
            showAlert(Alert.AlertType.WARNING, "Nessuna forma selezionata", "Seleziona una forma per applicare il flip orizzontale.");
        }
    }

    @FXML
    private void toggleRotateInput() {
        boolean visible = rotateInputField.isVisible();
        rotateInputField.setVisible(!visible);
        rotateInputField.setManaged(!visible);
    }

    @FXML
    private void onRotateAngleChanged(KeyEvent event) {
        ShapeInterface selected = selectionManager.getSelectedShape();
        if (selected == null) return;

        String text = rotateInputField.getText();
        if (text == null || text.isBlank()) return;

        if (!text.matches("-?\\d{1,3}(\\.\\d+)?")) return;

        try {
            double newAngle = Double.parseDouble(text);
            if (newAngle < -360 || newAngle > 360) return;

            double oldAngle = selected.getRotation();
            if (Double.compare(oldAngle, newAngle) != 0) {
                RotateCommand command = new RotateCommand(selected, oldAngle, newAngle);
                command.execute();
                commandHistory.push(command);

                selectionManager.updateSelectionRectangle();
            }

        } catch (NumberFormatException ignored) {
        }
    }


    private void toggleFlipControls(boolean visible) {
        verticalFlipButton.setVisible(visible);
        verticalFlipLabel.setVisible(visible);

        horizontalFlipButton.setVisible(visible);
        horizontalFlipLabel.setVisible(visible);

        rotateButton.setVisible(visible);
        rotateLabel.setVisible(visible);

        rotateArrowButton.setVisible(visible);
        rotateArrowButton.setManaged(visible);
        if (!visible) {
            rotateInputField.setVisible(false);
        }
    }


    /**
     * Imposta il gestore degli eventi per il click del mouse sull'area di disegno (anchorPane)
     * quando è attiva la {@code PolygonStrategy}.
     * <p>
     * Questo metodo intercetta i click del mouse sull'anchorPane e:
     * <ul>
     *   <li>Inoltra le coordinate e il tipo di pulsante premuto alla {@code PolygonStrategy} per la gestione logica del disegno del poligono.</li>
     *   <li>Visualizza in tempo reale la forma in costruzione come anteprima (preview).</li>
     *   <li>Quando l'utente termina il disegno (clic destro), ottiene la forma definitiva, rimuove l'anteprima e aggiunge la forma al modello tramite il pattern Command.</li>
     * </ul>
     * Il comando {@code AddShapeCommand} viene eseguito e memorizzato nello stack della cronologia per supportare operazioni come annullamento/redo.
     * </p>
     *
     * @see group12ahsoftwarearchitecturedesign.Strategy.PolygonStrategy
     * @see group12ahsoftwarearchitecturedesign.Command.AddShapeCommand
     */
    private void setupPolygonRightClickHandler() {
        anchorPane.setOnMouseClicked(event -> {
            if (drawingManager.getStrategy() instanceof PolygonStrategy polygonStrategy) {
                Optional<ShapeInterface> result = polygonStrategy.handleMouseClick(
                        event.getX(),
                        event.getY(),
                        event.getButton(),
                        colorPickerOutline.getValue(),
                        colorPickerFill.getValue()
                );

                Node currentPreview = polygonStrategy.getPreviewShape();
                if (currentPreview != null && !anchorPane.getChildren().contains(currentPreview)) {
                    anchorPane.getChildren().add(currentPreview);
                }

                if (result.isPresent()) {
                    if (currentPreview != null) {
                        anchorPane.getChildren().remove(currentPreview);
                    }

                    AddShapeCommand command = new AddShapeCommand(model, result.get());
                    command.execute();
                    commandHistory.push(command);
                }

                event.consume();
            }
        });
    }

    public void changeFillColor(Color color) {
        selectionManager.changeFillColor(color);
    }

    public void changeStrokeColor(Color color) {
        selectionManager.changeStrokeColor(color);
    }

    private void resetCanvas() {
        fileOperationManager.createNewFile();

        var gridPane = gridZoomManager.getGridPane();
        anchorPane.getChildren().removeIf(node -> node != gridPane);

        model.getShapes().clear();
        commandHistory.clear();

        if (gridPane != null && !anchorPane.getChildren().contains(gridPane)) {
            anchorPane.getChildren().add(0, gridPane);
        } else if (gridPane != null) {
            gridPane.toBack();
        }
    }
}