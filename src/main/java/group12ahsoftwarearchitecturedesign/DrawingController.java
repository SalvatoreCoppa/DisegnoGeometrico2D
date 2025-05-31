package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.*;
import group12ahsoftwarearchitecturedesign.Creator.EllipseCreator;
import group12ahsoftwarearchitecturedesign.Creator.LineCreator;
import group12ahsoftwarearchitecturedesign.Creator.RectCreator;
import group12ahsoftwarearchitecturedesign.Creator.TextCreator;
import group12ahsoftwarearchitecturedesign.Manager.DrawingManager;
import group12ahsoftwarearchitecturedesign.Manager.FileOperationManager;
import group12ahsoftwarearchitecturedesign.Manager.ResizeManager;
import group12ahsoftwarearchitecturedesign.Manager.SelectionManager;
import group12ahsoftwarearchitecturedesign.Shape.AbstractShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.Shape.TextShape;
import group12ahsoftwarearchitecturedesign.Strategy.EllipseStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.LineStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.RectStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.TextStrategy;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.collections.ListChangeListener;

import javafx.scene.image.ImageView;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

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
    private Label rotateLabel;

    private DrawingManager drawingManager;

    private SelectionManager selectionManager;

    private ResizeManager resizeManager;


    // === Inizializzazione ===

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        model = new DrawingModel();
        drawingManager = new DrawingManager(anchorPane, model, commandHistory);
        selectionManager = new SelectionManager(anchorPane, model, drawingManager, commandHistory);
        fileOperationManager = new FileOperationManager(model);
        resizeManager = new ResizeManager(anchorPane, model, commandHistory, selectionManager);
        textCreator = new TextCreator();

        drawingManager.setupDrawingListener();
        selectionManager.setupContextMenuHandler();
        setupTextControls(); // Chiamata per inizializzare i controlli del testo

        gridOnIcon = new Image(getClass().getResource("/img/gridon.png").toExternalForm());
        gridOffIcon = new Image(getClass().getResource("/img/gridoff.png").toExternalForm());

        // Imposta stato iniziale
        gridImageView.setImage(gridOffIcon);
        gridSlider.setVisible(false);

        // Listener per il bottone
        gridButton.setOnAction(event -> toggleGrid());

        textInputField.textProperty().addListener((obs, oldText, newText) -> {
            textCreator.setContent(newText);
        });
        toggleTextControls(false);

        // Inizialmente nascondi i controlli flip
        toggleFlipControls(false);

        // Listener per la selezione della forma nel SelectionManager
        selectionManager.selectedShapeProperty().addListener((obs, oldVal, newVal) -> {
            toggleFlipControls(newVal != null);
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
            if (e.getTarget() == anchorPane) {
                selectionManager.removeSelectionRectangle();
            }
        });
        selectionManager.setupContextMenuHandler();
        selectionManager.setResizeManager(resizeManager);
        setupModelListener();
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
        drawingManager.setDrawingStrategy(new LineStrategy(new LineCreator()), new LineCreator());
        toggleTextControls(false);
    }

    @FXML
    public void createNewRectangle() {
        shapesLabel.setText("Rectangle");
        drawingManager.setDrawingStrategy(new RectStrategy(new RectCreator()), new RectCreator());
        toggleTextControls(false);
    }

    @FXML
    public void createNewEllipse() {
        shapesLabel.setText("Ellipse");
        drawingManager.setDrawingStrategy(new EllipseStrategy(new EllipseCreator()), new EllipseCreator());
        toggleTextControls(false);
    }

    @FXML
    public void createNewText() {
        shapesLabel.setText("Text");

        textInputField.clear();

        // Imposta i valori iniziali nel TextCreator
        textCreator.setContent(textInputField.getText());
        textCreator.setFontSize(currentTextSize);

        drawingManager.setDrawingStrategy(new TextStrategy(textCreator), textCreator);
        toggleTextControls(true);
    }



    @FXML
    public void activateSelectionMode() {
        shapesLabel.setText("Shapes");
        drawingManager.setDrawingStrategy(null, null); // disattiva disegno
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
                        clearModelAndView();
                    }
                } else if (result.get() == buttonTypeDontSave) {
                    clearModelAndView();
                }
            }
        } else {
            clearModelAndView();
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

        var selected = selectionManager.getSelectedShape();

        // Se la figura selezionata è stata eliminata, rimuovi la selezione
        if (selected == null || !model.getShapes().contains(selected)) {
            selectionManager.removeSelectionRectangle();
        } else {
            selectionManager.updateSelectionRectangle();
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

    @FXML
    private void onIncreaseFontSize() {
        if (currentTextSize < MAX_TEXT_SIZE) {
            currentTextSize += 2;
            textCreator.setFontSize(currentTextSize);
        }
    }

    @FXML
    private void onDecreaseFontSize() {
        if (currentTextSize > MIN_TEXT_SIZE) {
            currentTextSize -= 2;
            textCreator.setFontSize(currentTextSize);
        }
    }

    @FXML
    private void onTextChanged() {
        textCreator.setContent(textInputField.getText());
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
    private void handleRotate() {
        //TODO
    }
    private void toggleFlipControls(boolean visible) {
        verticalFlipButton.setVisible(visible);
        verticalFlipButton.setManaged(visible);
        verticalFlipLabel.setVisible(visible);
        verticalFlipLabel.setManaged(visible);

        horizontalFlipButton.setVisible(visible);
        horizontalFlipButton.setManaged(visible);
        horizontalFlipLabel.setVisible(visible);
        horizontalFlipLabel.setManaged(visible);

        rotateButton.setVisible(visible);
        rotateButton.setManaged(visible);
        rotateLabel.setVisible(visible);
        rotateLabel.setManaged(visible);
    }
}