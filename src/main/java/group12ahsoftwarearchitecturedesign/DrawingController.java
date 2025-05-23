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
import javafx.scene.control.Alert;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.MenuButton;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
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
    //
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
    private DrawingModel model;
    private DrawingStrategy strategy;

    public CommandHistory getCommandHistory() {
        return commandHistory;
    }


    /**
     * Inizializza il controller alla creazione della vista.
     * Imposta listener, colori, strategia iniziale e gestione del modello.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        model = new DrawingModel();
        strategy = null;

        setupModelListener();
        setupColorPickers();
        setupMouseHandlers();
    }

    /**
     * Configura i gestori del mouse per avviare, aggiornare e concludere il disegno.
     */
    private void setupMouseHandlers() {
        anchorPane.setOnMousePressed(event -> {
            if (strategy != null) {
                strategy.onMousePressed(event.getX(), event.getY());
                Node preview = strategy.getPreviewShape();
                if (preview != null && !anchorPane.getChildren().contains(preview)) {
                    anchorPane.getChildren().add(preview);
                }
            }
        });

        anchorPane.setOnMouseDragged(event -> {
            if (strategy != null) {
                strategy.onMouseDragged(event.getX(), event.getY());
            }
        });

        anchorPane.setOnMouseReleased(event -> {
            if (strategy != null) {
                Node preview = strategy.getPreviewShape();
                if (preview != null) {
                    anchorPane.getChildren().remove(preview);
                }

                strategy.onMouseReleased(event.getX(), event.getY()).ifPresent(shape -> {
                    DrawingCommand addCommand = new AddShapeCommand(model, shape);
                    addCommand.execute();
                    commandHistory.push(addCommand);
                });
            }
        });
    }

    private void ShapeSelection(Node shape) {
        shape.setOnMouseClicked(event -> {
            if (event.getButton() != MouseButton.SECONDARY) {
                return;
            }
            event.consume();

            for (Node node : anchorPane.getChildren()) {
                node.setStyle("");
            }

            shape.setStyle("-fx-stroke: black; -fx-stroke-width: 2; -fx-stroke-dash-array: 4 4;");

            selectedShape = shape;
        });
    }


    /**
     * Configura il listener del modello per aggiungere o rimuovere elementi dalla vista.
     */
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

    /**
     * Imposta i listener per la scelta dei colori (contorno e riempimento).
     */
    private void setupColorPickers() {
        colorPickerOutline.setOnAction(e -> {
            if (selectedShape instanceof javafx.scene.shape.Shape) {
                ShapeInterface target = model.findByNode(selectedShape);
                if (target != null) {
                    DrawingCommand cmd = new ChangeStrokeColorCommand(model, target, colorPickerOutline.getValue());
                    cmd.execute();
                    commandHistory.push(cmd);
                }
            } else if (strategy != null) {
                strategy.setStrokeColor(colorPickerOutline.getValue()); // per anteprima
            }
        });

        colorPickerFill.setOnAction(e -> {
            if (selectedShape instanceof javafx.scene.shape.Shape) {
                ShapeInterface target = model.findByNode(selectedShape);
                if (target != null) {
                    DrawingCommand cmd = new ChangeFillColorCommand(model, target, colorPickerFill.getValue());
                    cmd.execute();
                    commandHistory.push(cmd);
                }
            } else if (strategy != null) {
                strategy.setFillColor(colorPickerFill.getValue()); // per anteprima
            }
        });
    }

    /**
     * Cambia la strategia di disegno attiva.
     *
     * @param newStrategy la nuova strategia da attivare
     */
    private void setStrategy(DrawingStrategy newStrategy) {
        this.strategy = newStrategy;
        updateStrategyColors();
    }

    /**
     * Applica i colori scelti ai parametri della strategia corrente.
     */
    private void updateStrategyColors() {
        strategy.setStrokeColor(colorPickerOutline.getValue());
        strategy.setFillColor(colorPickerFill.getValue());
    }

    public AnchorPane getAnchorPane() {
        return anchorPane;
    }


    /**
     * Seleziona la strategia per disegnare linee.
     */
    @FXML
    public void createNewLine() {
        setStrategy(new LineStrategy(new LineCreator()));
    }

    /**
     * Seleziona la strategia per disegnare rettangoli.
     */
    @FXML
    public void createNewRectangle() {
        setStrategy(new RectStrategy(new RectCreator()));
    }

    /**
     * Seleziona la strategia per disegnare ellissi.
     */
    @FXML
    public void createNewEllipse() {
        setStrategy(new EllipseStrategy(new EllipseCreator()));
    }

    /**
     * Salva il disegno corrente su file JSON.
     */
    @FXML
    public void saveDrawingToFile() {
        if (!anchorPane.getChildren().isEmpty()) {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Salva disegno");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File JSON", "*.json"));
            File file = fileChooser.showSaveDialog(anchorPane.getScene().getWindow());

            if (file != null) {
                DrawingCommand saveCommand = new SaveCommand(model.getShapes(), file);
                saveCommand.execute();
            }
        }
    }

    /**
     * Crea un nuovo disegno, chiedendo conferma all’utente se necessario.
     */
    @FXML
    public void newFile() {
        if (!anchorPane.getChildren().isEmpty()) {
            var alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
            alert.setTitle("Conferma");
            alert.setHeaderText("Vuoi salvare il disegno corrente prima di creare un nuovo file?");
            alert.setContentText("Scegli un'opzione:");

            var buttonTypeSave = new javafx.scene.control.ButtonType("Salva");
            var buttonTypeDontSave = new javafx.scene.control.ButtonType("Non salvare");
            var buttonTypeCancel = new javafx.scene.control.ButtonType("Annulla", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);

            alert.getButtonTypes().setAll(buttonTypeSave, buttonTypeDontSave, buttonTypeCancel);
            Optional<javafx.scene.control.ButtonType> result = alert.showAndWait();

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
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    @FXML
    public void openDrawingFromFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Drawing File");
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

    /**
     * Annulla l’ultima azione eseguita (Undo).
     */
    @FXML
    public void undoAction() {
        DrawingCommand undoCmd = new UndoCommand(commandHistory);
        undoCmd.execute();
    }

    @FXML
    public void applyFillColor() {
        if (selectedShape instanceof ShapeInterface shape) {
            DrawingCommand cmd = new ChangeFillColorCommand(model, shape, colorPickerFill.getValue());
            cmd.execute();
            commandHistory.push(cmd);
        }
    }

    @FXML
    public void applyStrokeColor() {
        if (selectedShape instanceof ShapeInterface shape) {
            DrawingCommand cmd = new ChangeStrokeColorCommand(model, shape, colorPickerOutline.getValue());
            cmd.execute();
            commandHistory.push(cmd);
        }
    }
}
