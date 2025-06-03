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

/**
 * Controller principale per l'applicazione di disegno.
 * Gestisce l'interazione dell'utente con l'interfaccia grafica,
 * coordinando le operazioni di disegno, selezione, modifica, salvataggio/caricamento
 * e gestione della cronologia dei comandi.
 */
public class DrawingController implements Initializable {

    /**
     * Storico dei comandi per supportare le funzionalità di undo/redo.
     */
    private final CommandHistory commandHistory = new CommandHistory();

    /**
     * Valore minimo consentito per la dimensione del testo.
     */
    private final int MIN_TEXT_SIZE = 8;

    /**
     * Valore massimo consentito per la dimensione del testo.
     */
    private final int MAX_TEXT_SIZE = 72;

    /**
     * Gestore delle operazioni di salvataggio e caricamento file.
     */
    private FileOperationManager fileOperationManager;

    /**
     * Modello dei dati che contiene tutte le forme disegnate.
     */
    private DrawingModel model;

    /**
     * Gestore della logica di disegno e delle strategie attive.
     */
    private DrawingManager drawingManager;

    /**
     * Gestore della selezione delle forme e delle interazioni collegate.
     */
    private SelectionManager selectionManager;

    /**
     * Gestore del ridimensionamento delle forme tramite maniglie.
     */
    private ResizeManager resizeManager;

    /**
     * Gestore della griglia e dello zoom per il pannello di disegno.
     */
    private GridZoomManager gridZoomManager;

    /**
     * Creatore della forma testuale, legato alla strategia di disegno del testo.
     */
    private TextCreator textCreator;

    /**
     * Dimensione corrente del testo selezionata dall’utente.
     */
    private int currentTextSize = 16;

    /**
     * Indica se la griglia è attualmente visibile.
     */
    private boolean isGridOn = false;

    /**
     * Icona utilizzata quando la griglia è attiva.
     */
    private Image gridOnIcon;

    /**
     * Icona utilizzata quando la griglia è disattivata.
     */
    private Image gridOffIcon;


    @FXML
    private AnchorPane anchorPane;
    @FXML
    private ScrollPane scrollPane;

    @FXML
    private ColorPicker colorPickerFill;
    @FXML
    private ColorPicker colorPickerOutline;

    @FXML
    private TextField textInputField;
    @FXML
    private Button plusTextSizeButton;
    @FXML
    private Button minusTextSizeButton;
    @FXML
    private Label textSizeLabel;

    @FXML
    private Label shapesLabel;
    @FXML
    private MenuButton menuShapes;

    @FXML
    private Button gridButton;
    @FXML
    private ImageView gridImageView;
    @FXML
    private Slider gridSlider;
    @FXML
    private Slider zoomSlider;

    @FXML
    private Button rotateButton;
    @FXML
    private Button rotateArrowButton;
    @FXML
    private TextField rotateInputField;
    @FXML
    private Label rotateLabel;

    @FXML
    private Button horizontalFlipButton;
    @FXML
    private Label horizontalFlipLabel;
    @FXML
    private Button verticalFlipButton;
    @FXML
    private Label verticalFlipLabel;


    /**
     * Inizializza il controller dopo che il suo elemento radice è stato completamente elaborato.
     * Questo metodo viene chiamato automaticamente dal framework JavaFX.
     * Configura tutti i gestori, manager e listener necessari per il funzionamento dell'applicazione.
     *
     * @param url            La posizione utilizzata per risolvere i percorsi relativi per l'oggetto radice, o null se la posizione non è nota.
     * @param resourceBundle Le risorse utilizzate per localizzare l'oggetto radice, o null se le risorse non sono state trovate.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        model = new DrawingModel();
        textCreator = new TextCreator();

        drawingManager = new DrawingManager(anchorPane, model, commandHistory);
        selectionManager = new SelectionManager(anchorPane, model, drawingManager, commandHistory);
        resizeManager = new ResizeManager(anchorPane, commandHistory, selectionManager);
        fileOperationManager = new FileOperationManager(model);
        gridZoomManager = new GridZoomManager(anchorPane, scrollPane, gridSlider, zoomSlider, model);

        selectionManager.setResizeManager(resizeManager);
        selectionManager.setupContextMenuHandler();
        drawingManager.setupDrawingListener();

        setupTextControls();
        toggleTextControls(false);
        toggleFlipControls(false);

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

    /**
     * Crea e restituisce un TextFormatter per il campo di input dell'angolo di rotazione.
     * Il formatter permette l'inserimento di numeri decimali tra -360 e 360.
     *
     * @return Un TextFormatter configurato per accettare valori numerici validi per un angolo.
     */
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

    /**
     * Configura lo ScrollPane e l'AnchorPane sottostante per supportare lo scrolling e il posizionamento.
     * Imposta le dimensioni preferite e minime dell'AnchorPane per creare un'area di disegno virtuale più grande,
     * e centra inizialmente la vista dello ScrollPane.
     */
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

    /**
     * Restituisce l'istanza della cronologia dei comandi.
     *
     * @return L'oggetto {@link CommandHistory} utilizzato per gestire le operazioni di undo/redo.
     */
    public CommandHistory getCommandHistory() {
        return commandHistory;
    }

    /**
     * Restituisce l'istanza dell'AnchorPane principale dove vengono disegnate le forme.
     *
     * @return L'oggetto {@link AnchorPane} che funge da area di disegno.
     */
    public AnchorPane getAnchorPane() {
        return anchorPane;
    }

    /**
     * Attiva la modalità di disegno per le linee.
     * Imposta la strategia di disegno su {@link LineStrategy} e aggiorna l'etichetta.
     * Disattiva i controlli specifici per il testo.
     */
    @FXML
    public void createNewLine() {
        shapesLabel.setText("Line");
        drawingManager.setDrawingStrategy(new LineStrategy(new LineCreator()));
        toggleTextControls(false);
    }

    /**
     * Attiva la modalità di disegno per i rettangoli.
     * Imposta la strategia di disegno su {@link RectStrategy} e aggiorna l'etichetta.
     * Disattiva i controlli specifici per il testo.
     */
    @FXML
    public void createNewRectangle() {
        shapesLabel.setText("Rectangle");
        drawingManager.setDrawingStrategy(new RectStrategy(new RectCreator()));
        toggleTextControls(false);
    }

    /**
     * Attiva la modalità di disegno per le ellissi.
     * Imposta la strategia di disegno su {@link EllipseStrategy} e aggiorna l'etichetta.
     * Disattiva i controlli specifici per il testo.
     */
    @FXML
    public void createNewEllipse() {
        shapesLabel.setText("Ellipse");
        drawingManager.setDrawingStrategy(new EllipseStrategy(new EllipseCreator()));
        toggleTextControls(false);
    }

    /**
     * Attiva la modalità di disegno per il testo.
     * Imposta la strategia di disegno su {@link TextStrategy} e aggiorna l'etichetta.
     * Abilita i controlli specifici per il testo (campo di input, dimensione font).
     */
    @FXML
    public void createNewText() {
        shapesLabel.setText("Text");

        textInputField.clear();


        textCreator.setContent(textInputField.getText());
        textCreator.setFontSize(currentTextSize);

        drawingManager.setDrawingStrategy(new TextStrategy(textCreator));
        toggleTextControls(true);
    }

    /**
     * Attiva la modalità di disegno per i poligoni.
     * Imposta la strategia di disegno su {@link PolygonStrategy} e aggiorna l'etichetta.
     * Disattiva i controlli specifici per il testo.
     */
    @FXML
    public void createNewPolygon() {
        shapesLabel.setText("Polygon");
        textInputField.clear();
        drawingManager.setDrawingStrategy(new PolygonStrategy(new PolygonCreator()));
        toggleTextControls(false);
    }

    /**
     * Attiva la modalità di selezione delle forme.
     * Imposta la strategia di disegno su {@code null} per disabilitare il disegno di nuove forme.
     * Rimuove qualsiasi gruppo di selezione attualmente visualizzato.
     */
    @FXML
    public void activateSelectionMode() {
        shapesLabel.setText("Shapes");
        drawingManager.setDrawingStrategy(null);
        selectionManager.removeSelectionGroup();
    }

    /**
     * Configura un listener per le modifiche alla lista delle forme nel modello.
     * Ogni volta che la lista delle forme cambia (aggiunta/rimozione),
     * aggiorna i nodi figli dell'AnchorPane per riflettere lo stato corrente del modello.
     * Assicura che la griglia sia sempre dietro le forme e configura
     * le interazioni di selezione per le nuove forme.
     */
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

    /**
     * Salva il disegno corrente su un file.
     * Invoca il {@link FileOperationManager} per gestire la logica di salvataggio
     * e mostra un alert in caso di fallimento dell'operazione.
     */
    @FXML
    public void saveDrawingToFile() {
        boolean success = fileOperationManager.saveDrawingToFile(anchorPane.getScene().getWindow());
        if (!success) {
            showAlert(Alert.AlertType.ERROR, "Errore", "Nessuna forma da salvare o salvataggio annullato.");
        }
    }

    /**
     * Inizia la creazione di un nuovo file di disegno.
     * Se il disegno corrente contiene forme, chiede all'utente se desidera salvarlo
     * prima di procedere. Reset l'area di disegno dopo la conferma.
     */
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

    /**
     * Apre un disegno da un file.
     * Invoca il {@link FileOperationManager} per gestire la logica di apertura
     * e mostra un alert in caso di fallimento o selezione di un file non valido.
     */
    @FXML
    public void openDrawingFromFile() {
        boolean success = fileOperationManager.openDrawingFromFile(anchorPane.getScene().getWindow());
        if (!success) {
            showAlert(Alert.AlertType.ERROR, "Errore", "Seleziona un file valido (.json).");
        }
    }

    /**
     * Esegue l'azione di annullamento (undo) dell'ultimo comando.
     * Utilizza la {@link CommandHistory} per ripristinare lo stato precedente.
     * Aggiorna lo stato di selezione e il rettangolo di selezione in base all'azione di undo.
     */
    @FXML
    public void undoAction() {
        DrawingCommand undoCmd = new UndoCommand(commandHistory);
        undoCmd.execute();

        var selected = selectionManager.getSelectedShape();

        if (selected == null || !model.getShapes().contains(selected)) {
            selectionManager.removeSelectionGroup();
            selectionManager.setSelectedShape(null);
            rotateInputField.setText("");
        } else {
            selectionManager.updateSelectionRectangle();
            rotateInputField.setText(String.valueOf((int) selected.getRotation()));
        }
    }

    /**
     * Mostra un alert all'utente.
     *
     * @param type    Il tipo di alert (es. Alert.AlertType.ERROR, Alert.AlertType.WARNING).
     * @param title   Il titolo della finestra dell'alert.
     * @param content Il messaggio principale dell'alert.
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    /**
     * Configura i controlli per la gestione del testo (campo input e bottoni dimensione font).
     * Aggiunge listener per aggiornare il contenuto del {@link TextCreator}
     * e per modificare la dimensione del font in anteprima durante il disegno.
     */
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

    /**
     * Abilita o disabilita la visibilità dei controlli specifici per la gestione del testo.
     *
     * @param visible {@code true} per rendere i controlli visibili e gestiti, {@code false} altrimenti.
     */
    private void toggleTextControls(boolean visible) {
        textInputField.setVisible(visible);
        textInputField.clear();
        plusTextSizeButton.setVisible(visible);
        minusTextSizeButton.setVisible(visible);
        textSizeLabel.setVisible(visible);
    }

    /**
     * Attiva/disattiva la visualizzazione della griglia di sfondo.
     * Aggiorna l'icona del bottone e la visibilità dello slider della griglia.
     * Invoca il {@link GridZoomManager} per gestire la logica della griglia.
     */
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

    /**
     * Gestisce l'azione di capovolgimento verticale della forma selezionata.
     * Se una forma è selezionata, esegue il comando {@link VerticalFlipCommand}
     * e lo aggiunge alla cronologia dei comandi.
     * Se nessuna forma è selezionata, mostra un avviso.
     */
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

    /**
     * Gestisce l'azione di capovolgimento orizzontale della forma selezionata.
     * Se una forma è selezionata, esegue il comando {@link HorizontalFlipCommand}
     * e lo aggiunge alla cronologia dei comandi.
     * Se nessuna forma è selezionata, mostra un avviso.
     */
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

    /**
     * Attiva/disattiva la visibilità del campo di input per la rotazione.
     * Questo metodo è collegato al bottone "Ruota" nell'interfaccia utente.
     */
    @FXML
    private void toggleRotateInput() {
        boolean visible = rotateInputField.isVisible();
        rotateInputField.setVisible(!visible);
        rotateInputField.setManaged(!visible);
    }

    /**
     * Gestisce la modifica dell'angolo di rotazione tramite il campo di input.
     * Quando l'utente rilascia un tasto, se una forma è selezionata e il valore è numerico valido,
     * applica la rotazione tramite un {@link RotateCommand} e lo aggiunge alla cronologia.
     *
     * @param event L'evento di rilascio del tasto.
     */
    @FXML
    private void onRotateAngleChanged(KeyEvent event) {
        ShapeInterface selected = selectionManager.getSelectedShape();
        if (selected == null) return;

        String text = rotateInputField.getText();

        if (text == null || text.isBlank()) {
            double oldAngle = selected.getRotation();
            if (oldAngle != 0) {
                RotateCommand resetCommand = new RotateCommand(selected, oldAngle, 0);
                resetCommand.execute();
                commandHistory.push(resetCommand);
            }
            selectionManager.updateSelectionRectangle();
            return;
        }

        if (!text.matches("-?\\d{1,3}(\\.\\d+)?")) return;

        try {
            double newAngle = Double.parseDouble(text);
            if (newAngle < -360 || newAngle > 360) return;

            double oldAngle = selected.getRotation();
            if (Double.compare(oldAngle, newAngle) != 0) {
                RotateCommand command = new RotateCommand(selected, oldAngle, newAngle);
                command.execute();
                commandHistory.push(command);
            }

            selectionManager.updateSelectionRectangle();

        } catch (NumberFormatException ignored) {
        }
    }

    /**
     * Abilita o disabilita la visibilità dei controlli relativi al flip (verticale, orizzontale) e rotazione.
     * Questi controlli sono visibili solo quando una forma è selezionata.
     *
     * @param visible {@code true} per rendere i controlli visibili, {@code false} altrimenti.
     */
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

    /**
     * Cambia il colore di riempimento della forma attualmente selezionata.
     * Questo metodo è collegato al ColorPicker del colore di riempimento nell'interfaccia utente.
     *
     * @param color Il nuovo colore di riempimento selezionato.
     */
    public void changeFillColor(Color color) {
        selectionManager.changeFillColor(color);
    }

    /**
     * Cambia il colore del contorno della forma attualmente selezionata.
     * Questo metodo è collegato al ColorPicker del colore del contorno nell'interfaccia utente.
     *
     * @param color Il nuovo colore del contorno selezionato.
     */
    public void changeStrokeColor(Color color) {
        selectionManager.changeStrokeColor(color);
    }

    /**
     * Resetta l'area di disegno, rimuovendo tutte le forme dal modello
     * e svuotando la cronologia dei comandi. Mantiene la griglia se è attiva.
     * Questo metodo è chiamato per iniziare un nuovo disegno o dopo aver salvato/non salvato.
     */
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