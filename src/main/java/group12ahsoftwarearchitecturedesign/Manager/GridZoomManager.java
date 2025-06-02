package group12ahsoftwarearchitecturedesign.Manager;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.ListChangeListener;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

/**
 * Gestisce la logica di visualizzazione per la griglia e lo zoom sull'area di disegno.
 * Assicura che la griglia copra l'intera area logica e che le scrollbar appaiano
 * correttamente in base al contenuto disegnato e al livello di zoom.
 */
public class GridZoomManager {

    private static final double BASE_GRID_SPACING = 5.0;
    private static final double CANVAS_EXTENSION_PADDING = 100.0;
    private final AnchorPane anchorPane;
    private final ScrollPane scrollPane;
    private final Slider gridSlider;
    private final Slider zoomSlider;
    private final DrawingModel model;
    private final DoubleProperty currentZoomLevel = new SimpleDoubleProperty(1.0);
    private Pane gridPane;
    private double canvasLogicalWidth;
    private double canvasLogicalHeight;

    /**
     * Costruisce un GridZoomManager.
     *
     * @param anchorPane L'AnchorPane che rappresenta l'area di disegno.
     * @param scrollPane Lo ScrollPane che contiene l'AnchorPane, usato per gestire lo zoom.
     * @param gridSlider Lo Slider per controllare la spaziatura della griglia.
     * @param zoomSlider Lo Slider per controllare il livello di zoom.
     * @param model      Il modello di disegno, necessario per calcolare i bounds delle forme.
     */
    public GridZoomManager(AnchorPane anchorPane, ScrollPane scrollPane, Slider gridSlider, Slider zoomSlider, DrawingModel model) {
        this.anchorPane = anchorPane;
        this.scrollPane = scrollPane;
        this.gridSlider = gridSlider;
        this.zoomSlider = zoomSlider;
        this.model = model;

        setupGridPane();
        setupListeners();
        setupModelListener();

        Platform.runLater(() -> {
            Bounds viewportBounds = scrollPane.getViewportBounds();
            canvasLogicalWidth = Math.max(anchorPane.getPrefWidth(), viewportBounds.getWidth());
            canvasLogicalHeight = Math.max(anchorPane.getPrefHeight(), viewportBounds.getHeight());

            setZoomLevel(zoomSlider.getValue());
        });
    }

    /**
     * Inizializza il pane della griglia e lo aggiunge come primo figlio dell'anchorPane.
     * Questo garantisce che la griglia venga sempre disegnata dietro agli altri elementi.
     */
    private void setupGridPane() {
        gridPane = new Pane();
        gridPane.setMouseTransparent(true);
        gridPane.setStyle("-fx-background-color: transparent;");
        gridPane.setVisible(false);

        anchorPane.getChildren().add(0, gridPane);
        AnchorPane.setTopAnchor(gridPane, 0.0);
        AnchorPane.setBottomAnchor(gridPane, 0.0);
        AnchorPane.setLeftAnchor(gridPane, 0.0);
        AnchorPane.setRightAnchor(gridPane, 0.0);
    }

    /**
     * Imposta i listener per gli slider della griglia e dello zoom,
     * e per il ridimensionamento della viewport dello ScrollPane.
     */
    private void setupListeners() {
        if (gridSlider != null) {
            gridSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                if (gridPane.isVisible()) {
                    drawGrid(newVal.doubleValue());
                }
            });
        }

        if (zoomSlider != null) {
            zoomSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                double scaleFactor = newVal.doubleValue();
                updateZoom(scaleFactor);
            });
        }

        scrollPane.viewportBoundsProperty().addListener((obs, oldBounds, newBounds) -> {
            updateCanvasSize();
        });
    }

    /**
     * Aggiunge un listener al DrawingModel per reagire ai cambiamenti nelle forme.
     * Quando le forme cambiano, ricalcola la dimensione logica del canvas.
     */
    private void setupModelListener() {
        model.getShapes().addListener((ListChangeListener<ShapeInterface>) change -> {
            updateCanvasSize();
        });
    }

    /**
     * Ricalcola la dimensione logica del canvas (canvasLogicalWidth, canvasLogicalHeight)
     * in base al bounding box di tutte le forme e alla dimensione della viewport dello ScrollPane.
     * Quindi, chiama i metodi per aggiornare le dimensioni dell'AnchorPane e la scala.
     */
    public void updateCanvasSize() {
        Bounds combinedShapesBounds = calculateCombinedShapesBounds();
        Bounds viewportBounds = scrollPane.getViewportBounds();

        double newLogicalWidth = Math.max(anchorPane.getPrefWidth(), viewportBounds.getWidth());
        double newLogicalHeight = Math.max(anchorPane.getPrefHeight(), viewportBounds.getHeight());

        if (combinedShapesBounds != null) {
            newLogicalWidth = Math.max(newLogicalWidth, combinedShapesBounds.getMaxX() + CANVAS_EXTENSION_PADDING);
            newLogicalHeight = Math.max(newLogicalHeight, combinedShapesBounds.getMaxY() + CANVAS_EXTENSION_PADDING);
        }

        if (Math.abs(newLogicalWidth - canvasLogicalWidth) > 0.1 || Math.abs(newLogicalHeight - canvasLogicalHeight) > 0.1) {
            canvasLogicalWidth = newLogicalWidth;
            canvasLogicalHeight = newLogicalHeight;
            updateAnchorPaneProperties();
            if (gridPane.isVisible()) {
                drawGrid(gridSlider.getValue());
            }
        }
        updateAnchorPaneScaleAndScroll();
    }

    /**
     * Calcola il bounding box combinato di tutte le forme nel modello.
     * Questo metodo è cruciale per l'espansione dinamica del canvas.
     *
     * @return Un Bounds che racchiude tutte le forme, o null se non ci sono forme.
     */
    private Bounds calculateCombinedShapesBounds() {
        Bounds combinedBounds = null;
        for (ShapeInterface shape : model.getShapes()) {
            Node node = shape.getNode();
            if (node != null) {
                Bounds shapeLocalBounds = node.getBoundsInLocal();
                Bounds shapeTransformedBounds = node.localToParent(shapeLocalBounds);

                if (combinedBounds == null) {
                    combinedBounds = shapeTransformedBounds;
                } else {
                    combinedBounds = union(combinedBounds, shapeTransformedBounds);
                }
            }
        }
        return combinedBounds;
    }

    /**
     * Unisce due oggetti Bounds, creando un nuovo BoundingBox che li contiene entrambi.
     *
     * @param b1 Il primo Bounds.
     * @param b2 Il secondo Bounds.
     * @return Un nuovo BoundingBox che è l'unione dei due Bounds.
     */
    private Bounds union(Bounds b1, Bounds b2) {
        double minX = Math.min(b1.getMinX(), b2.getMinX());
        double minY = Math.min(b1.getMinY(), b2.getMinY());
        double maxX = Math.max(b1.getMaxX(), b2.getMaxX());
        double maxY = Math.max(b1.getMaxY(), b2.getMaxY());
        return new BoundingBox(minX, minY, maxX - minX, maxY - minY);
    }

    /**
     * Attiva o disattiva la visibilità della griglia.
     *
     * @param isGridOn True per mostrare la griglia, false per nasconderla.
     */
    public void toggleGrid(boolean isGridOn) {
        gridPane.setVisible(isGridOn);
        if (isGridOn) {
            drawGrid(gridSlider.getValue());
        } else {
            clearGrid();
        }
    }

    /**
     * Disegna le linee della griglia sul gridPane.
     * La griglia viene disegnata sulle dimensioni LOGICHE del canvas.
     *
     * @param spacingMultiplier Un moltiplicatore ottenuto dallo slider per determinare la spaziatura delle linee.
     */
    private void drawGrid(double spacingMultiplier) {
        clearGrid();

        double actualGridSpacing = BASE_GRID_SPACING * spacingMultiplier;

        gridPane.setPrefWidth(canvasLogicalWidth);
        gridPane.setPrefHeight(canvasLogicalHeight);

        for (double x = 0; x <= canvasLogicalWidth; x += actualGridSpacing) {
            Line line = new Line(x, 0, x, canvasLogicalHeight);
            line.setStroke(Color.LIGHTGRAY);
            line.setStrokeWidth(0.5);
            line.setMouseTransparent(true);
            gridPane.getChildren().add(line);
        }

        for (double y = 0; y <= canvasLogicalHeight; y += actualGridSpacing) {
            Line line = new Line(0, y, canvasLogicalWidth, y);
            line.setStroke(Color.LIGHTGRAY);
            line.setStrokeWidth(0.5);
            line.setMouseTransparent(true);
            gridPane.getChildren().add(line);
        }

        gridPane.toBack();
    }

    /**
     * Rimuove tutte le linee della griglia dal gridPane.
     */
    private void clearGrid() {
        gridPane.getChildren().clear();
    }

    /**
     * Imposta il livello di zoom visuale e aggiorna le proprietà dello ScrollPane.
     * Questa funzione viene chiamata da setZoomLevel e viewportBoundsProperty listener.
     */
    public void updateAnchorPaneScaleAndScroll() {
        updateAnchorPaneProperties();

        Platform.runLater(scrollPane::requestLayout);

        if (gridPane.isVisible()) {
            drawGrid(gridSlider.getValue());
        }
    }

    /**
     * Aggiorna le proprietà prefWidth/prefHeight e minWidth/minHeight dell'AnchorPane.
     * Questi valori rappresentano la dimensione LOGICA del canvas (a 1.0x zoom) per lo ScrollPane.
     */
    private void updateAnchorPaneProperties() {
        anchorPane.prefWidthProperty().unbind();
        anchorPane.prefHeightProperty().unbind();
        anchorPane.minWidthProperty().unbind();
        anchorPane.minHeightProperty().unbind();

        anchorPane.setPrefWidth(canvasLogicalWidth);
        anchorPane.setPrefHeight(canvasLogicalHeight);

        anchorPane.setMinWidth(canvasLogicalWidth);
        anchorPane.setMinHeight(canvasLogicalHeight);

        Platform.runLater(anchorPane::requestLayout);
    }

    /**
     * Imposta il livello di zoom per l'area di disegno.
     *
     * @param zoomFactor Il fattore di zoom desiderato (es. 1.0 per 100%, 2.0 per 200%).
     */
    public void setZoomLevel(double zoomFactor) {
        currentZoomLevel.set(zoomFactor);
        updateZoom(zoomFactor);
        updateAnchorPaneProperties();
    }

    /**
     * Applica lo zoom al contenuto dell'AnchorPane e aggiorna la posizione delle scrollbar
     * per mantenere il centro della vista.
     *
     * @param scaleFactor Il fattore di scala da applicare.
     */
    private void updateZoom(double scaleFactor) {
        Node content = anchorPane;
        ScrollPane scrollPane = this.scrollPane;

        Bounds viewportBounds = scrollPane.getViewportBounds();
        Bounds contentBounds = content.getBoundsInParent();

        double viewportCenterX = scrollPane.getHvalue() * (contentBounds.getWidth() - viewportBounds.getWidth()) + viewportBounds.getWidth() / 2;
        double viewportCenterY = scrollPane.getVvalue() * (contentBounds.getHeight() - viewportBounds.getHeight()) + viewportBounds.getHeight() / 2;

        content.setScaleX(scaleFactor);
        content.setScaleY(scaleFactor);

        Bounds newContentBounds = content.getBoundsInParent();

        double newHValue = (viewportCenterX * scaleFactor - viewportBounds.getWidth() / 2) / (newContentBounds.getWidth() - viewportBounds.getWidth());
        double newVValue = (viewportCenterY * scaleFactor - viewportBounds.getHeight() / 2) / (newContentBounds.getHeight() - viewportBounds.getHeight());

        scrollPane.setHvalue(clamp(newHValue));
        scrollPane.setVvalue(clamp(newVValue));
    }

    /**
     * Limita un valore double a un intervallo compreso tra 0 e 1.
     *
     * @param value Il valore da limitare.
     * @return Il valore compreso nell'intervallo [0, 1].
     */
    private double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }


    /**
     * Restituisce il gridPane. È necessario per il DrawingController per gestire il livello Z (Z-order).
     *
     * @return Il Pane che contiene le linee della griglia.
     */
    public Pane getGridPane() {
        return gridPane;
    }
}
