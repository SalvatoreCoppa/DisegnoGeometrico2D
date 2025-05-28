package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.*;
import group12ahsoftwarearchitecturedesign.Creator.EllipseCreator;
import group12ahsoftwarearchitecturedesign.Creator.LineCreator;
import group12ahsoftwarearchitecturedesign.Creator.RectCreator;
import group12ahsoftwarearchitecturedesign.Shape.EllipseShape;
import group12ahsoftwarearchitecturedesign.Shape.LineShape;
import group12ahsoftwarearchitecturedesign.Shape.RectShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.Strategy.DrawingStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.EllipseStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.LineStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.RectStrategy;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

/**
 * Controller principale per la gestione dell'applicazione di disegno grafico.
 * <p>
 * Questa classe gestisce:
 * <ul>
 * <li>Le inizializzazioni dell'interfaccia e del modello</li>
 * <li>Le strategie di disegno selezionabili</li>
 * <li>Gli eventi utente sul canvas</li>
 * <li>Le operazioni di salvataggio, caricamento e undo</li>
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
    private ColorPicker dynamicColorPicker = new ColorPicker();
    /**
     * Menu contestuale mostrato al click destro.
     */
    private final ContextMenu contextMenu = new ContextMenu();
    /**
     * Posizione dell'ultimo click destro sul canvas.
     */
    private Point2D lastRightClickPosition = new Point2D(0, 0);
    /**
     * Riferimento alla forma copiata/tagliata negli appunti.
     */
    private ShapeInterface clipboard = null;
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

    // === FXML Elements ===

    /**
     * Menu a discesa per la selezione del tipo di forme da disegnare.
     */
    @FXML
    private MenuButton menuShapes;
    /**
     * ColorPicker per la selezione del colore di riempimento delle forme.
     */
    @FXML
    private ColorPicker colorPickerFill;
    /**
     * ColorPicker per la selezione del colore del contorno delle forme.
     */
    @FXML
    private ColorPicker colorPickerOutline;
    /**
     * Pannello principale dove vengono disegnate le forme.
     */
    @FXML
    private AnchorPane anchorPane;
    /**
     * Etichetta che visualizza il tipo di forma attualmente selezionato per il
     * disegno.
     */
    @FXML
    private Label shapesLabel;
    /**
     * Bottone per deselezionare la strategia di disegno e abilitare la
     * selezione/spostamento delle forme.
     */
    @FXML
    private Button btnSelect;

    // === Inizializzazione ===

    /**
     * Inizializza il controller: imposta il modello e i gestori degli eventi.
     * Questo metodo viene chiamato automaticamente dal framework JavaFX dopo che il
     * file FXML è stato caricato.
     *
     * @param url            La posizione utilizzata per risolvere i percorsi
     *                       relativi per l'oggetto radice o null se la posizione
     *                       non è nota.
     * @param resourceBundle Le risorse utilizzate per localizzare l'oggetto radice
     *                       o null se le risorse non sono state trovate.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        model = new DrawingModel();
        strategy = null;
        btnSelect.setOnAction(e -> strategy = null);
        setupModelListener();
        setupDrawingListener();
        anchorPane.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                Node target = e.getPickResult().getIntersectedNode();
                lastRightClickPosition = anchorPane.screenToLocal(e.getScreenX(), e.getScreenY());

                boolean clickedOnShape = target != null && target != anchorPane
                        && target instanceof javafx.scene.shape.Shape;

                if (strategy == null) {
                    if (clickedOnShape) {
                        selectedShape = target;
                        showContextMenu(target, e.getScreenX(), e.getScreenY());
                    } else {
                        selectedShape = null;
                        showContextMenu(null, e.getScreenX(), e.getScreenY());
                    }
                } else {
                    selectedShape = null;
                    showContextMenu(null, e.getScreenX(), e.getScreenY());
                }
            }
        });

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

    /**
     * Restituisce il {@link ColorPicker} dinamico riutilizzabile.
     * Questo ColorPicker viene utilizzato per mostrare popup di selezione colore al bisogno,
     * per modificare il colore del contorno o del riempimento di una forma esistente.
     *
     * @return L'istanza del {@link ColorPicker} dinamico.
     */
    public ColorPicker getDynamicColorPicker() {
        return dynamicColorPicker;
    }

    // === Strategie di disegno ===

    /**
     * Seleziona la strategia di disegno per la linea e aggiorna l'etichetta
     * dell'interfaccia.
     */
    @FXML
    public void createNewLine() {
        shapesLabel.setText("Line");
        setStrategy(new LineStrategy(new LineCreator()));
    }

    /**
     * Seleziona la strategia di disegno per il rettangolo e aggiorna l'etichetta
     * dell'interfaccia.
     */
    @FXML
    public void createNewRectangle() {
        shapesLabel.setText("Rectangle");
        setStrategy(new RectStrategy(new RectCreator()));
    }

    /**
     * Seleziona la strategia di disegno per l'ellisse e aggiorna l'etichetta
     * dell'interfaccia.
     */
    @FXML
    public void createNewEllipse() {
        shapesLabel.setText("Ellipse");
        setStrategy(new EllipseStrategy(new EllipseCreator()));
    }

    /**
     * Imposta la strategia di disegno corrente da utilizzare per creare nuove
     * forme.
     *
     * @param newStrategy la nuova strategia di disegno da applicare
     */
    private void setStrategy(DrawingStrategy newStrategy) {
        this.strategy = newStrategy;
    }

    /**
     * Configura un listener per la lista delle forme nel modello.
     * Questo listener risponde ai cambiamenti (aggiunta o rimozione) nella lista
     * delle forme,
     * aggiornando di conseguenza le forme visualizzate sull'AnchorPane e
     * configurandone l'interazione.
     */
    private void setupModelListener() {
        model.getShapes().addListener((ListChangeListener<ShapeInterface>) change -> {
            while (change.next()) {
                if (change.wasAdded()) {
                    for (ShapeInterface shape : change.getAddedSubList()) {
                        Node node = shape.getNode();
                        configureShapeSelection(node);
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
     * Imposta gli handler del mouse per l'area di disegno (anchorPane).
     * <p>
     * Gestisce:
     * <ul>
     * <li>Pressione del mouse per avviare il disegno</li>
     * <li>Trascinamento per mostrare un'anteprima della forma</li>
     * <li>Rilascio per confermare la forma e aggiungerla al modello</li>
     * </ul>
     */
    private void setupDrawingListener() {
        anchorPane.setOnMousePressed(event -> {
            if (contextMenu.isShowing()) {
                contextMenu.hide();
            }

            if (event.getButton() == MouseButton.PRIMARY) {
                if (strategy != null) {
                    strategy.onMousePressed(event.getX(), event.getY());
                    Node preview = strategy.getPreviewShape();
                    if (preview != null && !anchorPane.getChildren().contains(preview)) {
                        anchorPane.getChildren().add(preview);
                    }
                } else if (event.getTarget() == anchorPane) {
                    if (selectedShape != null) {
                        selectedShape.setStyle("");
                        selectedShape = null;
                    }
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

                strategy.onMouseReleased(event.getX(), event.getY(), colorPickerOutline.getValue(),
                                colorPickerFill.getValue())
                        .ifPresent(shape -> {
                            DrawingCommand addCommand = new AddShapeCommand(model, shape);
                            addCommand.execute();
                            commandHistory.push(addCommand);
                        });
            }
        });

    }

    /**
     * Configura gli handler per la selezione, il click destro e il trascinamento di
     * una forma.
     * Questo metodo viene chiamato quando una forma viene aggiunta all'area di
     * disegno.
     *
     * @param shape Il nodo (forma) da configurare.
     */
    private void configureShapeSelection(Node shape) {
        shape.setOnMouseEntered(e -> handleMouseEnter(shape));
        shape.setOnMouseExited(e -> handleMouseExit(shape));
        shape.setOnMouseClicked(e -> {
            if (strategy == null && e.getButton() == MouseButton.SECONDARY) {
                if (selectedShape != null && selectedShape != shape) {
                    selectedShape.setStyle("");
                }
                selectedShape = shape;
                lastRightClickPosition = anchorPane.screenToLocal(e.getScreenX(), e.getScreenY());
                showContextMenu(shape, e.getScreenX(), e.getScreenY());
            }
        });
        enableDrag(shape);
    }

    /**
     * Mostra un menu contestuale in base alla forma cliccata.
     * Se una forma è stata cliccata, il menu include opzioni per cancellare,
     * modificare colore, copiare, tagliare e ridimensionare.
     * Se nessuna forma è stata cliccata (click sul canvas), viene mostrata solo
     * l'opzione "Incolla".
     *
     * @param shape   Il nodo della forma su cui è stato fatto click destro, o null
     *                se il click è stato sul canvas.
     * @param screenX La coordinata X dello schermo dove mostrare il menu.
     * @param screenY La coordinata Y dello schermo dove mostrare il menu.
     */
    private void showContextMenu(Node shape, double screenX, double screenY) {
        contextMenu.getItems().clear();

        ImageView pasteIcon = new ImageView(new Image(getClass().getResourceAsStream("/img/paste.png")));
        pasteIcon.setFitWidth(16);
        pasteIcon.setFitHeight(16);

        MenuItem pasteItem = new MenuItem("Incolla forma", pasteIcon);
        pasteItem.setDisable(clipboard == null);
        pasteItem.setOnAction(e -> {
            if (clipboard != null) {
                ShapeInterface newShape = clipboard.duplicate();
                newShape.centerAt(lastRightClickPosition.getX(), lastRightClickPosition.getY());
                configureShapeSelection(newShape.getNode());
                DrawingCommand pasteCommand = new PasteShapeCommand(model, newShape);
                pasteCommand.execute();
                commandHistory.push(pasteCommand);
            }
        });
        contextMenu.getItems().add(pasteItem);

        if (shape != null) {
            ImageView deleteIcon = new ImageView(new Image(getClass().getResourceAsStream("/img/delete.png")));
            deleteIcon.setFitWidth(16);
            deleteIcon.setFitHeight(16);
            ImageView strokeColorIcon = new ImageView(
                    new Image(getClass().getResourceAsStream("/img/bordercolor.png")));
            strokeColorIcon.setFitWidth(16);
            strokeColorIcon.setFitHeight(16);
            ImageView fillColorIcon = new ImageView(new Image(getClass().getResourceAsStream("/img/bucket.png")));
            fillColorIcon.setFitWidth(16);
            fillColorIcon.setFitHeight(16);
            ImageView copyIcon = new ImageView(new Image(getClass().getResourceAsStream("/img/copy.png")));
            copyIcon.setFitWidth(16);
            copyIcon.setFitHeight(16);
            ImageView cutIcon = new ImageView(new Image(getClass().getResourceAsStream("/img/cut.png")));
            cutIcon.setFitWidth(16);
            cutIcon.setFitHeight(16);
            ImageView resizeIcon = new ImageView(new Image(getClass().getResourceAsStream("/img/resize.png")));
            resizeIcon.setFitWidth(16);
            resizeIcon.setFitHeight(16);

            ShapeInterface shapeObj = model.getShapes().stream()
                    .filter(s -> s.getNode() == shape)
                    .findFirst().orElse(null);

            if (shapeObj != null) {
                MenuItem deleteItem = new MenuItem("Cancella forma", deleteIcon);
                deleteItem.setOnAction(e -> {
                    DrawingCommand cmd = new DeleteShapeCommand(model, shapeObj);
                    cmd.execute();
                    commandHistory.push(cmd);
                    selectedShape = null;
                });

                MenuItem strokeItem = new MenuItem("Cambia colore contorno", strokeColorIcon);
                strokeItem.setOnAction(e -> {
                    Color initial = shapeObj.getStrokeColor();
                    showColorPickerPopup(initial, newColor -> {
                        DrawingCommand cmd = new ChangeStrokeColorCommand(model, shapeObj, newColor);
                        cmd.execute();
                        commandHistory.push(cmd);

                        if (shape instanceof javafx.scene.shape.Shape s) {
                            s.setStroke(newColor);
                        }
                        configureShapeSelection(shape);
                    }, screenX, screenY);
                });

                MenuItem fillItem = new MenuItem("Cambia colore riempimento", fillColorIcon);
                fillItem.setDisable(shapeObj instanceof LineShape);
                fillItem.setOnAction(e -> {
                    Color initial = shapeObj.getFillColor();
                    showColorPickerPopup(initial, newColor -> {
                        DrawingCommand cmd = new ChangeFillColorCommand(model, shapeObj, newColor);
                        cmd.execute();
                        commandHistory.push(cmd);
                        if (shape instanceof javafx.scene.shape.Shape s) {
                            s.setFill(newColor);
                        }
                        configureShapeSelection(shape);
                    }, screenX, screenY);
                });

                MenuItem copyItem = new MenuItem("Copia forma", copyIcon);
                copyItem.setOnAction(e -> {
                    clipboard = shapeObj.duplicate();
                    DrawingCommand cmd = new CopyShapeCommand(shapeObj);
                    cmd.execute();
                });

                MenuItem cutItem = new MenuItem("Taglia forma", cutIcon);
                cutItem.setOnAction(e -> {
                    clipboard = shapeObj.duplicate();
                    DrawingCommand cmd = new CutShapeCommand(model, shapeObj);
                    cmd.execute();
                    commandHistory.push(cmd);
                    selectedShape = null;
                });

                MenuItem resizeItem = new MenuItem("Ridimensiona forma", resizeIcon);
                resizeItem.setOnAction(event -> openResizeDialog());

                contextMenu.getItems().addAll(deleteItem, strokeItem, fillItem, copyItem, cutItem, resizeItem);
            }
        }

        contextMenu.show(anchorPane, screenX, screenY);
    }

    /**
     * Gestisce l'evento di ingresso del mouse su una forma.
     * Se non è selezionata una strategia di disegno, imposta il cursore a "MOVE"
     * per indicare che la forma è trascinabile.
     *
     * @param shape Il nodo (forma) su cui il mouse è entrato.
     */
    private void handleMouseEnter(Node shape) {
        if (strategy == null && shape instanceof javafx.scene.shape.Shape s) {
            s.setCursor(Cursor.MOVE);
        }
    }

    /**
     * Gestisce l'evento di uscita del mouse da una forma.
     * Se non è selezionata una strategia di disegno, ripristina il cursore a
     * "DEFAULT".
     *
     * @param shape Il nodo (forma) da cui il mouse è uscito.
     */
    private void handleMouseExit(Node shape) {
        if (strategy == null && shape instanceof javafx.scene.shape.Shape s) {
            s.setCursor(Cursor.DEFAULT);
        }
    }

    /**
     * Mostra un popup con un ColorPicker per permettere all'utente di scegliere un
     * colore.
     *
     * @param initialColor  il colore iniziale da mostrare nel ColorPicker
     * @param onColorChosen azione da eseguire quando l'utente seleziona un nuovo
     *                      colore
     * @param screenX       coordinata X (schermo) dove mostrare il popup
     * @param screenY       coordinata Y (schermo) dove mostrare il popup
     */
    private void showColorPickerPopup(Color initialColor, Consumer<Color> onColorChosen, double screenX, double screenY) {
        ColorPicker picker = new ColorPicker(initialColor);
        dynamicColorPicker = picker;

        ContextMenu colorPopup = new ContextMenu();
        CustomMenuItem colorItem = new CustomMenuItem(picker, false);
        colorPopup.getItems().add(colorItem);

        picker.setOnAction(e -> {
            onColorChosen.accept(picker.getValue());
            colorPopup.hide();
        });

        colorPopup.show(anchorPane.getScene().getWindow(), screenX, screenY);
    }

    /**
     * Abilita il trascinamento (spostamento) di una forma sull'AnchorPane.
     * Registra gli handler per gli eventi di pressione, trascinamento e rilascio
     * del mouse.
     * Al rilascio, se la forma è stata spostata, viene creato ed eseguito un
     * comando di spostamento.
     *
     * @param shape Il nodo (forma) a cui abilitare il trascinamento.
     */
    private void enableDrag(Node shape) {
        final double[] lastMouseX = new double[1];
        final double[] lastMouseY = new double[1];

        shape.setOnMousePressed(event -> {
            if (strategy == null && event.getButton() == MouseButton.PRIMARY) {
                lastMouseX[0] = event.getSceneX();
                lastMouseY[0] = event.getSceneY();
                shapesLabel.setText("Shapes");
            }
        });

        shape.setOnMouseDragged(event -> {
            if (strategy == null && event.getButton() == MouseButton.PRIMARY) {
                double deltaX = event.getSceneX() - lastMouseX[0];
                double deltaY = event.getSceneY() - lastMouseY[0];

                shape.setTranslateX(shape.getTranslateX() + deltaX);
                shape.setTranslateY(shape.getTranslateY() + deltaY);

                lastMouseX[0] = event.getSceneX();
                lastMouseY[0] = event.getSceneY();
            }
        });

        shape.setOnMouseReleased(event -> {
            if (strategy == null && event.getButton() == MouseButton.PRIMARY) {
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
     * Utilizza un FileChooser predefinito per selezionare il percorso e il nome del
     * file.
     * Chiama la versione sovraccaricata del metodo con il FileChooser.
     */
    @FXML
    public void saveDrawingToFile() {
        saveDrawingToFile(new FileChooser());
    }

    /**
     * Salva il disegno corrente su file utilizzando il FileChooser fornito.
     * <p>
     * Il disegno viene salvato in formato JSON, solo se ci sono elementi nella
     * scena.
     * L'utente può selezionare il percorso e il nome del file tramite la finestra
     * di dialogo.
     *
     * @param fileChooser il FileChooser da utilizzare per selezionare dove salvare
     *                    il file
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
     * Se l'area di disegno contiene forme, chiede all'utente se vuole salvare il
     * disegno attuale.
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
     * Se l'utente seleziona un file valido, viene eseguito il comando di
     * caricamento.
     * Se il file non è valido o non viene selezionato, viene mostrato un messaggio
     * di errore.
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

    /**
     * Apre una finestra di dialogo per consentire all'utente di ridimensionare la
     * forma selezionata.
     * La finestra di dialogo cambia i campi di input in base al tipo di forma
     * selezionata (Rettangolo, Ellisse, Linea).
     * Se l'utente applica le modifiche, viene creato ed eseguito un comando di
     * ridimensionamento.
     */
    private void openResizeDialog() {
        if (selectedShape == null) {
            showAlert(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona una forma da ridimensionare.");
            return;
        }
        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();
            if (newText.matches("\\d*")) {
                return change;
            }
            return null;
        };
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Ridimensiona la forma");
        dialog.setHeaderText("Inserisci le nuove dimensioni");

        ButtonType okButtonType = new ButtonType("Applica", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        TextField widthField = new TextField();
        widthField.setTextFormatter(new TextFormatter<>(filter));
        TextField heightField = new TextField();
        heightField.setTextFormatter(new TextFormatter<>(filter));
        TextField lengthField = new TextField();
        lengthField.setTextFormatter(new TextFormatter<>(filter));

        if (selectedShape instanceof javafx.scene.shape.Rectangle rect) {
            ShapeInterface shapeObj = model.getShapes().stream()
                    .filter(s -> s.getNode() == selectedShape)
                    .findFirst()
                    .orElse(null);
            content.getChildren().addAll(new Label("Nuova Larghezza:"), widthField,
                    new Label("Nuova Altezza:"), heightField);

            // Precompila con dimensioni attuali
            widthField.setText(String.valueOf(rect.getWidth()));
            heightField.setText(String.valueOf(rect.getHeight()));

            dialog.getDialogPane().setContent(content);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == okButtonType) {
                    try {
                        double newWidth = Double.parseDouble(widthField.getText());
                        double newHeight = Double.parseDouble(heightField.getText());


                        DrawingCommand resizeCommand = new ResizeRectangleCommand(model, (RectShape) shapeObj, newWidth, newHeight);
                        resizeCommand.execute();
                        commandHistory.push(resizeCommand);

                    } catch (NumberFormatException e) {
                        showAlert(Alert.AlertType.ERROR, "Errore", "Inserisci valori numerici validi.");
                    }
                }
                return null;
            });

        } else if (selectedShape instanceof javafx.scene.shape.Ellipse ellipse) {
            content.getChildren().addAll(new Label("Nuovo Raggio X:"), widthField,
                    new Label("Nuovo Raggio Y:"), heightField);
            ShapeInterface shapeObj = model.getShapes().stream()
                    .filter(s -> s.getNode() == selectedShape)
                    .findFirst()
                    .orElse(null);
            widthField.setText(String.valueOf(ellipse.getRadiusX()));
            heightField.setText(String.valueOf(ellipse.getRadiusY()));

            dialog.getDialogPane().setContent(content);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == okButtonType) {
                    try {
                        double newRadiusX = Double.parseDouble(widthField.getText());
                        double newRadiusY = Double.parseDouble(heightField.getText());
                        DrawingCommand resizeCommand = new ResizeEllipseCommand(model, (EllipseShape) shapeObj, newRadiusX, newRadiusY);
                        resizeCommand.execute();
                        commandHistory.push(resizeCommand);
                    } catch (NumberFormatException e) {
                        showAlert(Alert.AlertType.ERROR, "Errore", "Inserisci valori numerici validi.");
                    }
                }
                return null;
            });

        } else if (selectedShape instanceof javafx.scene.shape.Line) {
            TextField xField = new TextField();
            xField.setTextFormatter(new TextFormatter<>(filter));
            TextField yField = new TextField();
            yField.setTextFormatter(new TextFormatter<>(filter));
            TextField x2Field = new TextField();
            x2Field.setTextFormatter(new TextFormatter<>(filter));
            TextField y2Field = new TextField();
            y2Field.setTextFormatter(new TextFormatter<>(filter));

            content.getChildren().addAll(
                    new Label("Nuova X:"), xField,
                    new Label("Nuova Y:"), yField,
                    new Label("Nuova X2:"), x2Field,
                    new Label("Nuova Y2:"), y2Field
            );

            ShapeInterface shapeObj = model.getShapes().stream()
                    .filter(s -> s.getNode() == selectedShape)
                    .findFirst()
                    .orElse(null);

            LineShape lineShape = (LineShape) shapeObj;

            // Precompila i campi con i valori correnti
            xField.setText(String.valueOf(lineShape.getX()));
            yField.setText(String.valueOf(lineShape.getY()));
            x2Field.setText(String.valueOf(lineShape.getX2()));
            y2Field.setText(String.valueOf(lineShape.getY2()));

            dialog.getDialogPane().setContent(content);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == okButtonType) {
                    try {
                        double newX = Double.parseDouble(xField.getText());
                        double newY = Double.parseDouble(yField.getText());
                        double newX2 = Double.parseDouble(x2Field.getText());
                        double newY2 = Double.parseDouble(y2Field.getText());
                        DrawingCommand resizeCommand = new ResizeLineCommand(model, lineShape, newX, newY, newX2, newY2);
                        resizeCommand.execute();
                        commandHistory.push(resizeCommand);

                    } catch (NumberFormatException e) {
                        showAlert(Alert.AlertType.ERROR, "Errore", "Inserisci valori numerici validi.");
                    }
                }
                return null;
            });

        } else {
            showAlert(Alert.AlertType.WARNING, "Tipo non supportato", "La figura selezionata non supporta il ridimensionamento.");
            return;
        }

        dialog.showAndWait();
    }
}