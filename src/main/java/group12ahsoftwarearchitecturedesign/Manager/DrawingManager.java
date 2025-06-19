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
 * Manager principale per la gestione del disegno delle forme geometriche.
 * <p>
 * Coordina l'interazione tra le strategie di disegno ({@link DrawingStrategy}),
 * il modello dati ({@link DrawingModel}), la cronologia dei comandi ({@link CommandHistory})
 * e l'interfaccia grafica ({@link AnchorPane}).
 * </p>
 *
 * <p>
 * Utilizza il pattern Strategy per gestire dinamicamente diverse modalità di disegno
 * e il pattern Command per implementare le funzionalità di undo/redo.
 * </p>
 *
 * <h3>Gestione delle strategie:</h3>
 * <ul>
 *   <li><strong>Strategie standard</strong>: Utilizzano il ciclo mouse pressed → dragged → released</li>
 *   <li><strong>PolygonStrategy</strong>: Gestione speciale con click multipli e anteprima personalizzata</li>
 *   <li><strong>TextStrategy</strong>: Gestione particolare per l'inserimento di testo</li>
 * </ul>
 *
 * @author gruppo12
 * @see DrawingStrategy
 * @see PolygonStrategy
 * @see DrawingModel
 * @see CommandHistory
 */
public class DrawingManager {
    /** Strategia di disegno correntemente attiva */
    private DrawingStrategy strategy;

    /** Nodo JavaFX per la preview delle forme in costruzione (esclusi i poligoni) */
    private Node preview;

    /** Pannello principale dell'interfaccia dove vengono disegnate le forme */
    private final AnchorPane anchorPane;

    /** Modello dati che contiene tutte le forme disegnate */
    private final DrawingModel model;

    /** Cronologia dei comandi per implementare undo/redo */
    private final CommandHistory commandHistory;

    /**
     * Costruttore del DrawingManager.
     *
     * @param anchorPane pannello grafico principale dove vengono renderizzate le forme
     * @param model modello dati per la gestione delle forme
     * @param commandHistory cronologia dei comandi per undo/redo
     */
    public DrawingManager(AnchorPane anchorPane, DrawingModel model, CommandHistory commandHistory) {
        this.anchorPane = anchorPane;
        this.model = model;
        this.commandHistory = commandHistory;
    }
    /**
     * Imposta la strategia di disegno corrente.
     * <p>
     * Prima di cambiare strategia, esegue automaticamente la pulizia della strategia precedente
     * per rimuovere eventuali preview visibili e resettare lo stato interno.
     * </p>
     *
     * @param strategy nuova strategia di disegno da utilizzare
     * @see #cleanupCurrentStrategy()
     */
    public void setDrawingStrategy(DrawingStrategy strategy) {
        cleanupCurrentStrategy();
        this.strategy = strategy;
    }

    /**
     * Pulisce la strategia corrente prima di sostituirla.
     * <p>
     * Questo metodo si occupa di:
     * </p>
     * <ul>
     *   <li>Rimuovere le preview delle forme dall'interfaccia grafica</li>
     *   <li>Resettare lo stato interno delle strategie</li>
     *   <li>Gestire in modo specifico le peculiarità di {@link PolygonStrategy}</li>
     * </ul>
     *
     * <p>
     * <strong>Gestione speciale per PolygonStrategy:</strong><br>
     * I poligoni mantengono la loro preview internamente e richiedono una pulizia
     * dedicata attraverso il metodo {@code cleanup()}.
     * </p>
     *
     * @see PolygonStrategy#cleanup()
     */
    private void cleanupCurrentStrategy() {
        if (this.strategy == null) return;
        if (this.strategy instanceof PolygonStrategy) {
            PolygonStrategy polygonStrategy = (PolygonStrategy) this.strategy;
            Node polygonPreview = polygonStrategy.getPreviewShape();
            if (polygonPreview != null) {
                anchorPane.getChildren().remove(polygonPreview);
            }

            polygonStrategy.cleanup();
        }
        if (preview != null) {
            anchorPane.getChildren().remove(preview);
            preview = null;
        }
    }
    /**
     * Restituisce la strategia di disegno correntemente attiva.
     *
     * @return la strategia corrente, oppure {@code null} se nessuna strategia è impostata
     */
    public DrawingStrategy getStrategy() {
        return strategy;
    }

    /**
     * Configura i listener per gli eventi del mouse sull'AnchorPane.
     * <p>
     * Gestisce tre tipi di eventi mouse:
     * </p>
     * <ul>
     *   <li><strong>MousePressed</strong>: Avvia il disegno e crea la preview</li>
     *   <li><strong>MouseDragged</strong>: Aggiorna la forma durante il trascinamento</li>
     *   <li><strong>MouseReleased</strong>: Finalizza la forma e la aggiunge al modello</li>
     * </ul>
     *
     * <p>
     * <strong>Nota:</strong> {@link PolygonStrategy} è gestita separatamente
     * attraverso {@link #handlePolygonClick(MouseEvent)} perché utilizza
     * un paradigma di interazione diverso (click multipli).
     * </p>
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
                    handlePolygonClick(event);
                } else {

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
     * Gestisce gli eventi di click per la creazione di poligoni.
     * <p>
     * I poligoni utilizzano un paradigma di interazione diverso dalle altre forme:
     * </p>
     * <ul>
     *   <li><strong>Click sinistro</strong>: Aggiunge un punto al poligono</li>
     *   <li><strong>Click destro</strong>: Completa il poligono (se ha almeno 3 punti)</li>
     * </ul>
     *
     * <p>
     * Durante la costruzione viene mostrata un'anteprima del poligono in corso.
     * Al completamento, la forma viene aggiunta al modello tramite il pattern Command.
     * </p>
     *
     * @param event evento del mouse contenente coordinate e tipo di pulsante premuto
     * @see PolygonStrategy#handleMouseClick(double, double, MouseButton, Color, Color)
     */
    private void handlePolygonClick(MouseEvent event) {
        event.consume();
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
     * Gestisce il rilascio del mouse per strategie che non sono {@link PolygonStrategy}.
     * <p>
     * Questo metodo è utilizzato per finalizzare la creazione di forme attraverso
     * coordinate specifiche e colori personalizzati, tipicamente chiamato da
     * componenti dell'interfaccia utente che gestiscono la selezione dei colori.
     * </p>
     *
     * <p>
     * <strong>Esclusioni:</strong>
     * </p>
     * <ul>
     *   <li>{@link PolygonStrategy}: gestita separatamente con {@link #handlePolygonClick(MouseEvent)}</li>
     *   <li>{@link TextStrategy}: mantiene la sua preview per l'editing del testo</li>
     * </ul>
     *
     * @param x coordinata X del rilascio
     * @param y coordinata Y del rilascio
     * @param colorOutline colore del bordo della forma
     * @param colorFill colore di riempimento della forma
     */
    public void handleMouseReleased(double x, double y, Color colorOutline, Color colorFill) {
        if (strategy == null) return;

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