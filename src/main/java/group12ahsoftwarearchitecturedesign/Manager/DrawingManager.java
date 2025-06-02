package group12ahsoftwarearchitecturedesign.Manager;

import group12ahsoftwarearchitecturedesign.Command.AddShapeCommand;
import group12ahsoftwarearchitecturedesign.CommandHistory;
import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.Strategy.DrawingStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.PolygonStrategy;
import group12ahsoftwarearchitecturedesign.Strategy.TextStrategy;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;

import java.util.Optional;

/**
 * La classe {@code DrawingManager} gestisce il processo di disegno delle forme nell'interfaccia grafica.
 * <p>
 * Si occupa di ricevere gli input del mouse e delegare le operazioni di disegno
 * alla strategia corrente selezionata tramite il pattern Strategy.
 * Inoltre, registra i comandi di aggiunta forma nella cronologia per supportare operazioni di undo.
 */
public class DrawingManager {

    /**
     * Contenitore grafico su cui vengono disegnate le forme.
     */
    private final AnchorPane anchorPane;
    /**
     * Modello dei dati che contiene l'elenco delle forme disegnate.
     */
    private final DrawingModel model;
    /**
     * Cronologia dei comandi per supportare annullamento e ripetizione.
     */
    private final CommandHistory commandHistory;
    /**
     * Strategia di disegno attiva (es. rettangolo, poligono, testo).
     */
    private DrawingStrategy strategy;
    /**
     * Nodo di anteprima temporanea della forma durante il disegno.
     */
    private Node preview;

    /**
     * Costruttore del {@code DrawingManager}.
     *
     * @param anchorPane     pannello su cui disegnare le forme
     * @param model          modello dati contenente le forme
     * @param commandHistory oggetto per la gestione della cronologia dei comandi
     */
    public DrawingManager(AnchorPane anchorPane, DrawingModel model, CommandHistory commandHistory) {
        this.anchorPane = anchorPane;
        this.model = model;
        this.commandHistory = commandHistory;
    }

    /**
     * Imposta la strategia di disegno da utilizzare.
     *
     * @param strategy la strategia selezionata
     */
    public void setDrawingStrategy(DrawingStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Restituisce la strategia di disegno attuale.
     *
     * @return la strategia corrente
     */
    public DrawingStrategy getStrategy() {
        return strategy;
    }

    /**
     * Configura i listener del mouse sull'area di disegno per gestire le fasi:
     * pressione, trascinamento e rilascio.
     * <p>
     * Supporta il comportamento specifico per poligoni e altre forme.
     */
    public void setupDrawingListener() {
        anchorPane.setOnMousePressed(event -> {
            if (strategy != null && !(strategy instanceof PolygonStrategy)) {
                if (event.getButton() == MouseButton.PRIMARY) {
                    strategy.onMousePressed(event.getX(), event.getY());
                    preview = strategy.getPreviewShape();
                    if (preview != null && !anchorPane.getChildren().contains(preview)) {
                        anchorPane.getChildren().add(preview);
                    }
                }
            }
        });

        anchorPane.setOnMouseDragged(event -> {
            if (strategy != null && !(strategy instanceof PolygonStrategy)) {
                if (event.getButton() == MouseButton.PRIMARY) {
                    strategy.onMouseDragged(event.getX(), event.getY());
                }
            }
        });

        anchorPane.setOnMouseReleased(event -> {
            if (strategy != null) {
                if (strategy instanceof PolygonStrategy) {
                    // Gestione specifica per poligoni
                    handlePolygonClick(event);
                } else {
                    // Gestione per forme standard
                    if (event.getButton() == MouseButton.PRIMARY) {
                        if (preview != null) {
                            anchorPane.getChildren().remove(preview);
                            preview = null;
                        }

                        strategy.onMouseReleased(event.getX(), event.getY(), Color.BLACK, Color.TRANSPARENT)
                                .ifPresent(shape -> {
                                    AddShapeCommand command = new AddShapeCommand(model, shape);
                                    command.execute();
                                    commandHistory.push(command);
                                });
                    }
                }
            }
        });
    }

    /**
     * Gestisce il clic del mouse specifico per i poligoni.
     * <p>
     * Aggiunge progressivamente i vertici del poligono o lo completa al clic finale.
     *
     * @param event l'evento del mouse
     */
    private void handlePolygonClick(MouseEvent event) {
        event.consume(); // Blocca eventuali comportamenti di default

        PolygonStrategy polygonStrategy = (PolygonStrategy) strategy;

        Optional<ShapeInterface> result = polygonStrategy.handleMouseClick(
                event.getX(),
                event.getY(),
                event.getButton(),
                Color.BLACK,
                Color.TRANSPARENT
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
    }

    /**
     * Gestisce il rilascio del mouse per strategie non poligonali,
     * applicando il disegno definitivo della forma e registrando il comando.
     *
     * @param x            coordinata X del rilascio
     * @param y            coordinata Y del rilascio
     * @param colorOutline colore del contorno
     * @param colorFill    colore di riempimento
     */
    public void handleMouseReleased(double x, double y, Color colorOutline, Color colorFill) {
        if (strategy == null) return;

        // Ignora i poligoni, già gestiti in modo separato
        if (strategy instanceof PolygonStrategy) return;

        if (!(strategy instanceof TextStrategy) && preview != null) {
            anchorPane.getChildren().remove(preview);
            preview = null;
        }

        Optional<ShapeInterface> result = strategy.onMouseReleased(x, y, colorOutline, colorFill);
        result.ifPresent(shape -> {
            AddShapeCommand command = new AddShapeCommand(model, shape);
            command.execute();
            commandHistory.push(command);
        });
    }
}
