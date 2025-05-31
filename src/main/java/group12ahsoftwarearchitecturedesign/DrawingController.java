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
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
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
import javafx.stage.FileChooser;

import java.io.File;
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
    private Button btnSelect;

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
    private Button verticalFlipButton;

    @FXML
    private void handleVerticalFlip(ActionEvent event) {
        System.out.println("Vertical flip eseguito!");
        // TODO: aggiungi la logica per il flip verticale della figura selezionata
    }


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

        textInputField.textProperty().addListener((obs, oldText, newText) -> {
            textCreator.setContent(newText);
        });
        textInputField.setDisable(true);
        plusTextSizeButton.setDisable(true);
        minusTextSizeButton.setDisable(true);
        textSizeLabel.setDisable(true);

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

    }

    @FXML
    public void createNewRectangle() {
        shapesLabel.setText("Rectangle");
        drawingManager.setDrawingStrategy(new RectStrategy(new RectCreator()), new RectCreator());
        textInputField.setDisable(true);
        plusTextSizeButton.setDisable(true);
        minusTextSizeButton.setDisable(true);
        textSizeLabel.setDisable(true);
        textInputField.clear();
    }

    @FXML
    public void createNewEllipse() {
        shapesLabel.setText("Ellipse");
        drawingManager.setDrawingStrategy(new EllipseStrategy(new EllipseCreator()), new EllipseCreator());
        textInputField.setDisable(true);
        plusTextSizeButton.setDisable(true);
        minusTextSizeButton.setDisable(true);
        textSizeLabel.setDisable(true);
        textInputField.clear();
    }

    @FXML
    public void createNewText() {
        shapesLabel.setText("Text");

        textInputField.clear();

        // Imposta i valori iniziali nel TextCreator
        textCreator.setContent(textInputField.getText());
        textCreator.setFontSize(currentTextSize);

        drawingManager.setDrawingStrategy(new TextStrategy(textCreator), textCreator);
        textInputField.setDisable(false);
        plusTextSizeButton.setDisable(false);
        minusTextSizeButton.setDisable(false);
        textSizeLabel.setDisable(false);
    }



    @FXML
    public void activateSelectionMode() {
        shapesLabel.setText("Selection Mode");
        drawingManager.setDrawingStrategy(null, null); // disattiva disegno
        selectionManager.removeSelectionRectangle();  // pulizia eventuali selezioni
        textInputField.setDisable(true);
        plusTextSizeButton.setDisable(true);
        minusTextSizeButton.setDisable(true);
        textSizeLabel.setDisable(true);
        textInputField.clear();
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
        // Metodo usato normalmente nella GUI: crea un FileChooser reale
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salva disegno");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File JSON", "*.json"));

        File file = fileChooser.showSaveDialog(anchorPane.getScene().getWindow());
        if (file != null) {
            boolean success = fileOperationManager.saveDrawingToFile(file);
            if (!success) {
                showAlert(Alert.AlertType.ERROR, "Errore", "Nessuna forma da salvare.");
            }
        }
    }

    // Metodo alternativo solo per i test
    public void saveDrawingToFile(FileChooser fileChooser) {
        File file = fileChooser.showSaveDialog(anchorPane.getScene().getWindow());
        if (file != null) {
            fileOperationManager.saveDrawingToFile(file);  // versione con parametro File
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


}