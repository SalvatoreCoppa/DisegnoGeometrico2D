package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.*;
import group12ahsoftwarearchitecturedesign.Creator.*;
import group12ahsoftwarearchitecturedesign.Manager.*;
import group12ahsoftwarearchitecturedesign.Shape.AbstractShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.Shape.TextShape;
import group12ahsoftwarearchitecturedesign.Strategy.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.collections.ListChangeListener;

import javafx.scene.image.ImageView;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.UnaryOperator;

public class DrawingController implements Initializable {

    private FileOperationManager fileOperationManager;
    private final CommandHistory commandHistory = new CommandHistory();
    private DrawingModel model;

    private TextCreator textCreator; // Istanza specifica di TextCreator
    private int currentTextSize = 16; // default
    private final int MIN_TEXT_SIZE = 8;
    private final int MAX_TEXT_SIZE = 72;
    private boolean isGridOn = false;

    private Image gridOnIcon;
    private Image gridOffIcon;

    private GridZoomManager gridZoomManager;

    @FXML
    private ScrollPane scrollPane;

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

    @FXML private Label rotateLabel;

    @FXML private TextField rotateInputField;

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

    private DrawingManager drawingManager;

    private SelectionManager selectionManager;

    private ResizeManager resizeManager;

    @FXML
    private Slider sliderZoom;

    // === Inizializzazione ===

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        model = new DrawingModel();
        drawingManager = new DrawingManager(anchorPane, model, commandHistory);
        selectionManager = new SelectionManager(anchorPane, model, drawingManager, commandHistory);
        fileOperationManager = new FileOperationManager(model);
        resizeManager = new ResizeManager(anchorPane, commandHistory, selectionManager);
        textCreator = new TextCreator();
        gridZoomManager = new GridZoomManager(anchorPane, scrollPane, gridSlider, sliderZoom, model);
        drawingManager.setupDrawingListener();
        selectionManager.setupContextMenuHandler();
        setupTextControls(); // Chiamata per inizializzare i controlli del testo

        gridOnIcon = new Image(getClass().getResource("/img/gridon.png").toExternalForm());
        gridOffIcon = new Image(getClass().getResource("/img/gridoff.png").toExternalForm());

        // Imposta stato iniziale
        gridImageView.setImage(gridOffIcon);
        gridSlider.setVisible(false);
        gridSlider.setMin(3.0);
        gridSlider.setMax(15.0);
        sliderZoom.setMin(1.0);
        sliderZoom.setMax(2.0);
        sliderZoom.setValue(1.0);
        // Listener per il bottone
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

        // Inizialmente nascondi i controlli flip
        toggleFlipControls(false);

        // Listener per la selezione della forma nel SelectionManager
        selectionManager.selectedShapeProperty().addListener((obs, oldVal, newVal) -> {
            System.out.println("→ Listener attivato. newVal: " + newVal);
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
                    textCreator.setContent(""); // reset anche interno
                }
            }
        });

        anchorPane.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                Node clickedNode = e.getPickResult().getIntersectedNode();

                boolean clickedOutsideAnyShape = model.getShapes().stream()
                        .noneMatch(s -> s.getNode() == clickedNode);

                if (clickedOutsideAnyShape) {
                    System.out.println("→ Click su AnchorPane vuoto: clear selection");
                    selectionManager.setSelectedShape(null);
                }
            }
        });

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

        TextFormatter<String> formatter = new TextFormatter<>(filter);
        rotateInputField.setTextFormatter(formatter);

// Chiama onRotateAngleChanged ad ogni tasto premuto
        rotateInputField.setOnKeyReleased(this::onRotateAngleChanged);


        selectionManager.setupContextMenuHandler();
        selectionManager.setResizeManager(resizeManager);
        setupModelListener();
        setupPolygonRightClickHandler();
        configureScrollPane();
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
    // === Getter ===

    public CommandHistory getCommandHistory() {
        return commandHistory;
    }

    public AnchorPane getAnchorPane() {
        return anchorPane;
    }

    // === Strategie di disegno ===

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
        drawingManager.setDrawingStrategy(new PolygonStrategy( new PolygonCreator()));
        toggleTextControls(false);
    }

    @FXML
    public void activateSelectionMode() {
        shapesLabel.setText("Shapes");
        drawingManager.setDrawingStrategy(null); // disattiva disegno
        selectionManager.removeSelectionRectangle();  // pulizia eventuali selezioni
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

    // === Gestione file ===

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
                        fileOperationManager.createNewFile();
                        anchorPane.getChildren().clear();
                    }
                } else if (result.get() == buttonTypeDontSave) {
                    fileOperationManager.createNewFile();
                    anchorPane.getChildren().clear();
                }
            }
        } else {
            fileOperationManager.createNewFile();
            anchorPane.getChildren().clear();
        }
    }

    private void clearModelAndView() {
        model.getShapes().clear();  // Pulisce il modello
        anchorPane.getChildren().clear();  // Pulisce la vista (AnchorPane)
        selectionManager.removeSelectionRectangle(); // Rimuovi eventuali selezioni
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
        System.out.println("Undoing command: " + undoCmd.getClass().getSimpleName());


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


    // === Utility ===
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // === Gestione controlli testo ===
    private void setupTextControls() {
        // Listener per l'input del testo: aggiorna il TextCreator in tempo reale
        textInputField.textProperty().addListener((obs, oldText, newText) -> {
            // Aggiorna il contenuto nel TextCreator
            textCreator.setContent(newText);
            // Se la strategia corrente è TextStrategy e c'è un'anteprima, aggiorna il testo dell'anteprima
            if (drawingManager.getStrategy() instanceof TextStrategy) {
                Node preview = drawingManager.getStrategy().getPreviewShape();
                if (preview instanceof javafx.scene.text.Text) {
                    ((javafx.scene.text.Text) preview).setText(newText);
                }
            }
        });

        // Listener per il bottone "+" (aumenta dimensione testo)
        plusTextSizeButton.setOnAction(e -> {
            if (currentTextSize < MAX_TEXT_SIZE) {
                currentTextSize++;
                textSizeLabel.setText(String.valueOf(currentTextSize));
                // Aggiorna la dimensione nel TextCreator
                textCreator.setFontSize(currentTextSize);
                // Se la strategia corrente è TextStrategy e c'è un'anteprima, aggiorna la dimensione dell'anteprima
                if (drawingManager.getStrategy() instanceof TextStrategy) {
                    Node preview = drawingManager.getStrategy().getPreviewShape();
                    if (preview instanceof javafx.scene.text.Text) {
                        ((javafx.scene.text.Text) preview).setFont(javafx.scene.text.Font.font("SansSerif", currentTextSize));
                    }
                }
            }
        });

        // Listener per il bottone "-" (diminuisce dimensione testo)
        minusTextSizeButton.setOnAction(e -> {
            if (currentTextSize > MIN_TEXT_SIZE) {
                currentTextSize--;
                textSizeLabel.setText(String.valueOf(currentTextSize));
                // Aggiorna la dimensione nel TextCreator
                textCreator.setFontSize(currentTextSize);
                // Se la strategia corrente è TextStrategy e c'è un'anteprima, aggiorna la dimensione dell'anteprima
                if (drawingManager.getStrategy() instanceof TextStrategy) {
                    Node preview = drawingManager.getStrategy().getPreviewShape();
                    if (preview instanceof javafx.scene.text.Text) {
                        ((javafx.scene.text.Text) preview).setFont(javafx.scene.text.Font.font("SansSerif", currentTextSize));
                    }
                }
            }
        });

        // Imposta il testo iniziale nel campo input e nell'etichetta
        textInputField.setText(textCreator.getContent());
        textSizeLabel.setText(String.valueOf(currentTextSize));

        // Inizialmente disabilita i controlli del testo
        toggleTextControls(false);
    }

    private void toggleTextControls(boolean visible) {
        System.out.println("toggleFlipControls: " + visible);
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
            DrawingCommand flipCommand = new VerticalFlipCommand((AbstractShape) selected);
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
            // Assicurati che HorizontalFlipCommand prenda ShapeInterface come parametro
            DrawingCommand flipCommand = new HorizontalFlipCommand((AbstractShape) selected);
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
        rotateInputField.setManaged(!visible); // per layout automatici
    }


    @FXML
    private void onRotateAngleChanged(KeyEvent event) {
        ShapeInterface selected = selectionManager.getSelectedShape();
        if (selected == null) return;

        String text = rotateInputField.getText();
        if (text == null || text.isEmpty() || text.equals("-")) return;

        try {
            double newAngle = Double.parseDouble(text);
            double oldAngle = selected.getRotation();

            if (oldAngle != newAngle) {
                RotateCommand command = new RotateCommand(selected, oldAngle, newAngle);
                command.execute();
                commandHistory.push(command);

                // 🔄 Aggiorna il rettangolo di selezione visivamente
                selectionManager.updateSelectionRectangle();

                System.out.println("🔁 Rotate: " + oldAngle + "° → " + newAngle + "°");
            }
        } catch (NumberFormatException ignored) {
        }
    }



    private void toggleFlipControls(boolean visible) {
        System.out.println("toggleFlipControls: " + visible);

        verticalFlipButton.setVisible(visible);
        verticalFlipLabel.setVisible(visible);

        horizontalFlipButton.setVisible(visible);
        horizontalFlipLabel.setVisible(visible);

        rotateButton.setVisible(visible);
        rotateLabel.setVisible(visible);

        rotateArrowButton.setVisible(visible);
        rotateArrowButton.setManaged(visible);
        // Se la selezione scompare, nascondi anche il campo input dell'angolo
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
            if (drawingManager.getStrategy() instanceof PolygonStrategy) {
                PolygonStrategy polygonStrategy = (PolygonStrategy) drawingManager.getStrategy();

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

}