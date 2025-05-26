package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.*;
import group12ahsoftwarearchitecturedesign.Creator.EllipseCreator;
import group12ahsoftwarearchitecturedesign.Creator.LineCreator;
import group12ahsoftwarearchitecturedesign.Creator.RectCreator;
import group12ahsoftwarearchitecturedesign.Shape.AbstractShape;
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
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.stage.FileChooser;

import java.awt.*;
import java.io.File;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Consumer;

/**
 * Controller principale per la gestione dell'applicazione di disegno grafico.
 * <p>
 * Questa classe gestisce:
 * <ul>
 *     <li>Le inizializzazioni dell'interfaccia e del modello</li>
 *     <li>Le strategie di disegno selezionabili</li>
 *     <li>Gli eventi utente sul canvas</li>
 *     <li>Le operazioni di salvataggio, caricamento e undo</li>
 * </ul>
 */
public class DrawingController implements Initializable {

    // === Campi ===

    /**
     * Cronologia dei comandi per supportare l'operazione di undo.
     */
    private final CommandHistory commandHistory = new CommandHistory();

    /**
     * ColorPicker riutilizzabile per popup dinamici.
     */
    private final ColorPicker dynamicColorPicker = new ColorPicker();

    /**
     * Riferimento alla forma attualmente selezionata (se presente).
     */
    private Node selectedShape = null;

    /**
     * Modello dati che contiene la lista delle forme.
     */
    private DrawingModel model;

    /**
     * Strategia corrente per la creazione delle forme.
     */
    private DrawingStrategy strategy;

    /**
     * Offset del mouse usato per il trascinamento.
     */
    private double offsetX, offsetY;

    // === FXML Elements ===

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

    // === Inizializzazione ===

    /**
     * Inizializza il controller: imposta il modello e i gestori degli eventi.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        model = new DrawingModel();
        strategy = null;
        setupModelListener();
        setupMouseHandlers();
    }

    // === Getter ===

    /**
     * Restituisce la cronologia dei comandi per le operazioni undo.
     *
     * @return la CommandHistory corrente
     */
    public CommandHistory getCommandHistory() {
        return commandHistory;
    }

    /**
     * Restituisce il pannello di disegno principale.
     *
     * @return l'AnchorPane che contiene le forme
     */
    public AnchorPane getAnchorPane() {
        return anchorPane;
    }

    // === Strategie di disegno ===

    /**
     * Seleziona la strategia di disegno per la linea e aggiorna l'etichetta dell'interfaccia.
     */
    @FXML
    public void createNewLine() {
        shapesLabel.setText("Line");
        setStrategy(new LineStrategy(new LineCreator()));
    }

    /**
     * Seleziona la strategia di disegno per il rettangolo e aggiorna l'etichetta dell'interfaccia.
     */
    @FXML
    public void createNewRectangle() {
        shapesLabel.setText("Rectangle");
        setStrategy(new RectStrategy(new RectCreator()));
    }

    /**
     * Seleziona la strategia di disegno per l'ellisse e aggiorna l'etichetta dell'interfaccia.
     */
    @FXML
    public void createNewEllipse() {
        shapesLabel.setText("Ellipse");
        setStrategy(new EllipseStrategy(new EllipseCreator()));
    }

    /**
     * Imposta la strategia di disegno corrente da utilizzare per creare nuove forme.
     *
     * @param newStrategy la nuova strategia di disegno da applicare
     */
    private void setStrategy(DrawingStrategy newStrategy) {
        this.strategy = newStrategy;
    }


    /**
     * Imposta gli handler del mouse per l'area di disegno (anchorPane).
     * <p>
     * Gestisce:
     * <ul>
     *     <li>Pressione del mouse per avviare il disegno</li>
     *     <li>Trascinamento per mostrare un'anteprima della forma</li>
     *     <li>Rilascio per confermare la forma e aggiungerla al modello</li>
     * </ul>
     */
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

                strategy.onMouseReleased(event.getX(), event.getY(), colorPickerOutline.getValue(), colorPickerFill.getValue())
                        .ifPresent(shape -> {
                            DrawingCommand addCommand = new AddShapeCommand(model, shape);
                            addCommand.execute();
                            commandHistory.push(addCommand);
                        });
            }
        });
    }

    /**
     * Imposta un listener sul modello per reagire all'aggiunta o rimozione di forme.
     * <p>
     * Quando una forma viene aggiunta al modello:
     * <ul>
     *     <li>viene configurata per l'interazione (selezione, spostamento, menu)</li>
     *     <li>viene aggiunta al pannello grafico (anchorPane)</li>
     * </ul>
     * Quando una forma viene rimossa:
     * <ul>
     *     <li>viene eliminata graficamente dall'interfaccia</li>
     * </ul>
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
     * Mostra un popup con un ColorPicker per permettere all'utente di scegliere un colore.
     *
     * @param initialColor  il colore iniziale da mostrare nel ColorPicker
     * @param onColorChosen azione da eseguire quando l'utente seleziona un nuovo colore
     * @param screenX       coordinata X (schermo) dove mostrare il popup
     * @param screenY       coordinata Y (schermo) dove mostrare il popup
     */
    private void showColorPickerPopup(Color initialColor, Consumer<Color> onColorChosen, double screenX, double screenY) {
        dynamicColorPicker.setValue(initialColor);
        ContextMenu colorPopup = new ContextMenu();
        CustomMenuItem colorItem = new CustomMenuItem(dynamicColorPicker, false);
        colorPopup.getItems().add(colorItem);

        dynamicColorPicker.setOnAction(e -> {
            onColorChosen.accept(dynamicColorPicker.getValue());
            colorPopup.hide();
        });

        colorPopup.show(anchorPane.getScene().getWindow(), screenX, screenY);
    }

    /**
     * Configura il comportamento interattivo per una forma disegnata.
     * <p>
     * Per ogni forma aggiunta al pannello, vengono attivate:
     * <ul>
     *     <li>Un menu contestuale con le opzioni: cancella, cambia colore contorno, cambia colore riempimento</li>
     *     <li>La possibilità di selezionare e trascinare la forma</li>
     *     <li>La memorizzazione delle modifiche tramite comandi per supportare l'annullamento (Undo)</li>
     *     <li>La visualizzazione del bordo selezionato e la gestione del click fuori dalla forma per deselezionarla</li>
     * </ul>
     *
     * @param shape il nodo grafico della forma da configurare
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
                    Color initialColor = shapeObj.getStrokeColor();
                    showColorPickerPopup(initialColor, newColor -> {
                                DrawingCommand cmd = new ChangeStrokeColorCommand(model, shapeObj, newColor);
                                cmd.execute();
                                commandHistory.push(cmd);
                                if (selectedShape instanceof javafx.scene.shape.Shape s) {
                                    s.setStroke(newColor);
                                    s.getStrokeDashArray().clear();
                                }
                            }, MouseInfo.getPointerInfo().getLocation().getX(),
                            MouseInfo.getPointerInfo().getLocation().getY());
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
                    Color initialColor = shapeObj.getFillColor();
                    showColorPickerPopup(initialColor, newColor -> {
                                DrawingCommand cmd = new ChangeFillColorCommand(model, shapeObj, newColor);
                                cmd.execute();
                                commandHistory.push(cmd);
                                if (selectedShape instanceof javafx.scene.shape.Shape s) {
                                    s.setFill(newColor);
                                    s.getStrokeDashArray().clear();
                                }
                            }, MouseInfo.getPointerInfo().getLocation().getX(),
                            MouseInfo.getPointerInfo().getLocation().getY());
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
                    String strokeColor = "#000000";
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
                    shape.setTranslateX(0);
                    shape.setTranslateY(0);
                }
            }
        });
    }


    // === Gestione file ===

    /**
     * Apre una finestra di dialogo per salvare il disegno corrente su file.
     * <p>
     * Utilizza un FileChooser predefinito per selezionare il percorso e il nome del file.
     * Chiama la versione sovraccaricata del metodo con il FileChooser.
     */
    @FXML
    public void saveDrawingToFile() {
        saveDrawingToFile(new FileChooser());
    }

    /**
     * Salva il disegno corrente su file utilizzando il FileChooser fornito.
     * <p>
     * Il disegno viene salvato in formato JSON, solo se ci sono elementi nella scena.
     * L'utente può selezionare il percorso e il nome del file tramite la finestra di dialogo.
     *
     * @param fileChooser il FileChooser da utilizzare per selezionare dove salvare il file
     */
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

    /**
     * Gestisce la creazione di un nuovo disegno.
     * <p>
     * Se l'area di disegno contiene forme, chiede all'utente se vuole salvare il disegno attuale.
     * - Se l'utente salva, il disegno corrente viene salvato e poi svuotato.
     * - Se l'utente sceglie di non salvare, l'area viene semplicemente svuotata.
     * - Se non ci sono forme, il nuovo disegno viene creato direttamente.
     */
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

    /**
     * Apre un file JSON contenente un disegno e lo carica nell'interfaccia.
     * <p>
     * Mostra un file chooser che accetta solo file `.json`.
     * Se l'utente seleziona un file valido, viene eseguito il comando di caricamento.
     * Se il file non è valido o non viene selezionato, viene mostrato un messaggio di errore.
     */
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

    /**
     * Annulla l'ultima azione eseguita, se presente nella cronologia dei comandi.
     * <p>
     * Utilizza il pattern Command per invertire l'effetto dell'ultima operazione
     * (ad esempio: aggiunta, eliminazione, spostamento, modifica colore).
     */
    @FXML
    public void undoAction() {
        DrawingCommand undoCmd = new UndoCommand(commandHistory);
        undoCmd.execute();
    }

    // === Utility ===

    /**
     * Mostra un messaggio di tipo Alert all'utente.
     * <p>
     * Utilizzato per fornire notifiche, errori o conferme.
     *
     * @param type    il tipo di alert (es. ERROR, CONFIRMATION, INFORMATION)
     * @param title   il titolo della finestra dell'alert
     * @param content il testo del messaggio da visualizzare all'utente
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}