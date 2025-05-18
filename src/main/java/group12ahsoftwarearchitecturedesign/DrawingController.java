package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.DrawingCommand;
import group12ahsoftwarearchitecturedesign.Command.NewDrawingCommand;
import group12ahsoftwarearchitecturedesign.Command.SaveCommand;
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

/**
 * Controller principale per la gestione del disegno.
 * Gestisce l'interazione utente, la selezione della forma,
 * la gestione dei colori e il salvataggio dei disegni.
 */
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

    /**
     * Inizializza il controller, configurando il modello,
     * i listener e i selettori di colore.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        model = new DrawingModel();
        creator = null;
        strategy = null;

        setupModelListener();
        setupSceneClickReset();
        setupColorPickers();
    }

    /**
     * Configura il listener per aggiornare la vista quando le forme cambiano nel modello.
     */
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

    /**
     * Configura il reset della strategia di disegno se si clicca fuori dall'area di disegno.
     */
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

    /**
     * Imposta i listener per i color picker di riempimento e bordo,
     * aggiornando i colori della strategia corrente.
     */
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

    /**
     * Imposta la nuova strategia di disegno,
     * resettando quella precedente se presente.
     */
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

    /**
     * Azione invocata per iniziare a disegnare una linea.
     */
    @FXML
    public void createNewLine() {
        DrawingStrategy newStrategy = new LineStrategy(model, new LineCreator());
        setStrategy(newStrategy);
    }

    /**
     * Azione invocata per iniziare a disegnare un rettangolo.
     */
    @FXML
    public void createNewRectangle() {
        DrawingStrategy newStrategy = new RectStrategy(model, new RectCreator());
        setStrategy(newStrategy);
    }

    /**
     * Azione invocata per iniziare a disegnare un'ellisse.
     */
    @FXML
    public void createNewEllipse() {
        DrawingStrategy newStrategy = new EllipseStrategy(model, new EllipseCreator());
        setStrategy(newStrategy);
    }

    /**
     * Aggiorna i colori della strategia corrente con quelli scelti nei color picker.
     */
    private void updateStrategyColors() {
        strategy.setStrokeColor(colorPickerOutline.getValue());
        strategy.setFillColor(colorPickerFill.getValue());
    }

    /**
     * Gestisce il click sul pannello di disegno, inoltrando le coordinate alla strategia.
     */
    @FXML
    private void drawingSelected(MouseEvent event) {
        strategy.handleClick(event.getX(), event.getY());
    }

    /**
     * Salva il disegno corrente su file JSON tramite dialogo di salvataggio.
     */
    @FXML
    public void saveDrawingToFile() {
        FileChooser fileChooser = new FileChooser();
        if (!anchorPane.getChildren().isEmpty()){
            fileChooser.setTitle("Salva disegno");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File JSON", "*.json")); // cambia da PNG a JSON

            File file = fileChooser.showSaveDialog(anchorPane.getScene().getWindow());

            if (file != null) {
                FileManager fileManager = new FileManager();


                List<ShapeInterface> shapes = model.getShapes();

                SaveCommand saveCommand = new SaveCommand(fileManager, shapes, file);
                saveCommand.execute();
            }
        }
    }


    /**
     * Crea un nuovo file di disegno,
     * chiedendo all'utente se salvare prima di cancellare.
     */
    @FXML
    public void newFile() {
        if (!anchorPane.getChildren().isEmpty()) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
            alert.setTitle("Conferma");
            alert.setHeaderText("Vuoi salvare il disegno corrente prima di creare un nuovo file?");
            alert.setContentText("Scegli un'opzione:");

            javafx.scene.control.ButtonType buttonTypeSave = new javafx.scene.control.ButtonType("Salva");
            javafx.scene.control.ButtonType buttonTypeDontSave = new javafx.scene.control.ButtonType("Non salvare");
            javafx.scene.control.ButtonType buttonTypeCancel = new javafx.scene.control.ButtonType("Annulla", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);

            alert.getButtonTypes().setAll(buttonTypeSave, buttonTypeDontSave, buttonTypeCancel);

            java.util.Optional<javafx.scene.control.ButtonType> result = alert.showAndWait();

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
}
