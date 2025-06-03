package group12ahsoftwarearchitecturedesign.Manager;

import group12ahsoftwarearchitecturedesign.Command.*;
import group12ahsoftwarearchitecturedesign.CommandHistory;
import group12ahsoftwarearchitecturedesign.Shape.*;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code ResizeManager} gestisce il ridimensionamento delle forme selezionate all'interno dell'interfaccia grafica.
 * <p>
 * Supporta il ridimensionamento tramite maniglie (handle) attorno a un rettangolo di selezione
 * e registra ogni modifica come comando per supportare undo/redo.
 * Gestisce in modo differenziato il ridimensionamento di testi, rettangoli, ellissi, linee e poligoni.
 */
public class ResizeManager {

    private final AnchorPane anchorPane;
    private final CommandHistory commandHistory;
    private final SelectionManager selectionManager;

    private Rectangle selectionRect;
    private String handleId;

    private double startX, startY;
    private double originalX, originalY, originalWidth, originalHeight;
    private double oldScaleX, oldScaleY;
    private StretchTextCommand currentStretchCommand;

    /**
     * Costruttore del {@code ResizeManager}.
     *
     * @param anchorPane       il pannello grafico contenente le forme
     * @param commandHistory   la cronologia dei comandi (per undo/redo)
     * @param selectionManager il gestore della selezione corrente
     */
    public ResizeManager(AnchorPane anchorPane, CommandHistory commandHistory, SelectionManager selectionManager) {
        this.anchorPane = anchorPane;
        this.commandHistory = commandHistory;
        this.selectionManager = selectionManager;
    }

    /**
     * Abilita le maniglie di ridimensionamento intorno al rettangolo di selezione specificato.
     *
     * @param selectionRect il rettangolo di selezione attivo
     */
    public void enableResizeHandles(Rectangle selectionRect) {
        this.selectionRect = selectionRect;

        for (Node node : anchorPane.getChildren()) {
            if (node.getId() != null && node.getId().startsWith("resize-") && node instanceof Rectangle handle) {
                handle.setOnMousePressed(this::onMousePressed);
                handle.setOnMouseDragged(this::onMouseDragged);
                handle.setOnMouseReleased(this::onMouseReleased);
            }
        }
    }

    /**
     * Aggiorna la posizione delle maniglie (handle) di ridimensionamento in base alle dimensioni attuali del rettangolo di selezione.
     */
    private void updateHandlePositions() {
        for (Node node : anchorPane.getChildren()) {
            if (node instanceof Rectangle handle && handle.getId() != null && handle.getId().startsWith("resize-")) {
                double x = selectionRect.getX();
                double y = selectionRect.getY();
                double w = selectionRect.getWidth();
                double h = selectionRect.getHeight();

                switch (handle.getId()) {
                    case "resize-top-left" -> {
                        handle.setX(x - 4);
                        handle.setY(y - 4);
                    }
                    case "resize-top" -> {
                        handle.setX(x + w / 2 - 4);
                        handle.setY(y - 4);
                    }
                    case "resize-top-right" -> {
                        handle.setX(x + w - 4);
                        handle.setY(y - 4);
                    }
                    case "resize-right" -> {
                        handle.setX(x + w - 4);
                        handle.setY(y + h / 2 - 4);
                    }
                    case "resize-bottom-right" -> {
                        handle.setX(x + w - 4);
                        handle.setY(y + h - 4);
                    }
                    case "resize-bottom" -> {
                        handle.setX(x + w / 2 - 4);
                        handle.setY(y + h - 4);
                    }
                    case "resize-bottom-left" -> {
                        handle.setX(x - 4);
                        handle.setY(y + h - 4);
                    }
                    case "resize-left" -> {
                        handle.setX(x - 4);
                        handle.setY(y + h / 2 - 4);
                    }
                }
            }
        }
    }

    /**
     * Gestisce l'evento di pressione del mouse su una maniglia, salvando lo stato iniziale.
     *
     * @param event evento del mouse
     */
    private void onMousePressed(MouseEvent event) {
        handleId = ((Node) event.getSource()).getId();
        startX = event.getSceneX();
        startY = event.getSceneY();

        originalX = selectionRect.getX();
        originalY = selectionRect.getY();
        originalWidth = selectionRect.getWidth();
        originalHeight = selectionRect.getHeight();

        if (selectionManager.getSelectedShape() instanceof TextShape textShape) {
            Node node = textShape.getNode();
            oldScaleX = node.getScaleX();
            oldScaleY = node.getScaleY();
        }

        event.consume();
    }

    /**
     * Gestisce il trascinamento del mouse da una maniglia per ridimensionare la forma selezionata.
     *
     * @param event evento del mouse
     */
    private void onMouseDragged(MouseEvent event) {
        ShapeInterface shape = selectionManager.getSelectedShape();

        if (shape instanceof TextShape textShape) {
            boolean horizontal = handleId.contains("left") || handleId.contains("right");
            boolean vertical = handleId.contains("top") || handleId.contains("bottom");

            if (horizontal || vertical) {
                double deltaX = event.getSceneX() - startX;
                double deltaY = event.getSceneY() - startY;

                if (handleId.contains("left")) deltaX = -deltaX;
                if (handleId.contains("top")) deltaY = -deltaY;

                double newScaleX = horizontal ? Math.max(0.1, Math.abs(oldScaleX) + deltaX / 100.0) : Math.abs(oldScaleX);
                double newScaleY = vertical ? Math.max(0.1, Math.abs(oldScaleY) + deltaY / 100.0) : Math.abs(oldScaleY);

                if (oldScaleX < 0) newScaleX *= -1;
                if (oldScaleY < 0) newScaleY *= -1;

                if (currentStretchCommand != null) {
                    currentStretchCommand.undo();
                }

                currentStretchCommand = new StretchTextCommand(textShape, newScaleX, newScaleY);
                currentStretchCommand.execute();

                Bounds boundsInScene = textShape.getNode().localToScene(textShape.getNode().getBoundsInLocal());
                Bounds boundsInLocal = anchorPane.sceneToLocal(boundsInScene);

                selectionRect.setX(boundsInLocal.getMinX());
                selectionRect.setY(boundsInLocal.getMinY());
                selectionRect.setWidth(boundsInLocal.getWidth());
                selectionRect.setHeight(boundsInLocal.getHeight());

                updateHandlePositions();
            }

            event.consume();
            return;
        }

        // Gestione forme non testuali
        double dx = event.getSceneX() - startX;
        double dy = event.getSceneY() - startY;

        double newX = originalX;
        double newY = originalY;
        double newW = originalWidth;
        double newH = originalHeight;

        switch (handleId) {
            case "resize-right" -> {
                newW = Math.max(5, originalWidth + dx);
                newH = originalHeight; // Blocca altezza
            }
            case "resize-bottom" -> {
                newH = Math.max(5, originalHeight + dy);
                newW = originalWidth; // Blocca larghezza
            }
            case "resize-bottom-right" -> {
                newW = Math.max(5, originalWidth + dx);
                newH = Math.max(5, originalHeight + dy);
            }
            case "resize-left" -> {
                newW = Math.max(5, originalWidth - dx);
                newH = originalHeight; // Blocca altezza
                newX = originalX + (originalWidth - newW);
            }
            case "resize-top" -> {
                newH = Math.max(5, originalHeight - dy);
                newW = originalWidth; // Blocca larghezza
                newY = originalY + (originalHeight - newH);
            }
            case "resize-top-left" -> {
                newW = Math.max(5, originalWidth - dx);
                newH = Math.max(5, originalHeight - dy);
                newX = originalX + (originalWidth - newW);
                newY = originalY + (originalHeight - newH);
            }
            case "resize-top-right" -> {
                newW = Math.max(5, originalWidth + dx);
                newH = Math.max(5, originalHeight - dy);
                newY = originalY + (originalHeight - newH);
            }
            case "resize-bottom-left" -> {
                newW = Math.max(5, originalWidth - dx);
                newH = Math.max(5, originalHeight + dy);
                newX = originalX + (originalWidth - newW);
            }
        }

        selectionRect.setX(newX);
        selectionRect.setY(newY);
        selectionRect.setWidth(newW);
        selectionRect.setHeight(newH);
        updateHandlePositions();

        event.consume();
    }

    /**
     * Gestisce il rilascio del mouse dopo il ridimensionamento e applica il comando corrispondente.
     *
     * @param event evento del mouse
     */
    private void onMouseReleased(MouseEvent event) {
        ShapeInterface shape = selectionManager.getSelectedShape();
        if (shape != null) {
            double x = selectionRect.getX();
            double y = selectionRect.getY();
            double w = selectionRect.getWidth();
            double h = selectionRect.getHeight();

            if (shape instanceof RectShape rect) {
                ResizeRectangleCommand cmd = new ResizeRectangleCommand(rect, x, y, w, h);
                cmd.execute();
                commandHistory.push(cmd);

            } else if (shape instanceof EllipseShape ellipse) {
                double originalCenterX = ellipse.getX();
                double originalCenterY = ellipse.getY();
                double originalRadiusX = ellipse.getRadiusX();
                double originalRadiusY = ellipse.getRadiusY();

                double centerX = originalCenterX;
                double centerY = originalCenterY;
                double radiusX = originalRadiusX;
                double radiusY = originalRadiusY;

                // Determina il tipo di handle usato
                boolean horizontal = handleId.contains("left") || handleId.contains("right");
                boolean vertical = handleId.contains("top") || handleId.contains("bottom");

                if (horizontal) {
                    // aggiorna solo larghezza
                    radiusX = w / 2;
                    centerX = x + w / 2;
                }

                if (vertical) {
                    // aggiorna solo altezza
                    radiusY = h / 2;
                    centerY = y + h / 2;
                }

                // Crea ed esegue il comando solo se c'è stato un cambiamento
                if (radiusX != originalRadiusX || radiusY != originalRadiusY) {
                    ResizeEllipseCommand cmd = new ResizeEllipseCommand(ellipse, centerX, centerY, radiusX, radiusY);
                    cmd.execute();
                    commandHistory.push(cmd);
                }

            } else if (shape instanceof LineShape line) {
                double newX2 = x + w;
                double newY2 = y + h;

                ResizeLineCommand cmd = new ResizeLineCommand(line, x, y, newX2, newY2);
                cmd.execute();
                commandHistory.push(cmd);

            } else if (shape instanceof PolygonShape polygon) {
                List<Double> currentPoints = polygon.getPoints();

                double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
                double maxX = Double.MIN_VALUE, maxY = Double.MIN_VALUE;

                for (int i = 0; i < currentPoints.size(); i += 2) {
                    double pointX = currentPoints.get(i);
                    double pointY = currentPoints.get(i + 1);
                    minX = Math.min(minX, pointX);
                    maxX = Math.max(maxX, pointX);
                    minY = Math.min(minY, pointY);
                    maxY = Math.max(maxY, pointY);
                }

                double currentWidth = maxX - minX;
                double currentHeight = maxY - minY;

                double scaleX = currentWidth > 0 ? w / currentWidth : 1.0;
                double scaleY = currentHeight > 0 ? h / currentHeight : 1.0;

                List<Double> newPoints = new ArrayList<>();
                for (int i = 0; i < currentPoints.size(); i += 2) {
                    double oldX = currentPoints.get(i);
                    double oldY = currentPoints.get(i + 1);

                    double newX = x + (oldX - minX) * scaleX;
                    double newY = y + (oldY - minY) * scaleY;

                    newPoints.add(newX);
                    newPoints.add(newY);
                }

                ResizePolygonCommand cmd = new ResizePolygonCommand(polygon, newPoints);
                cmd.execute();
                commandHistory.push(cmd);

            } else if (shape instanceof TextShape && currentStretchCommand != null) {
                commandHistory.push(currentStretchCommand);
                currentStretchCommand = null;
            }

            selectionManager.removeSelectionRectangle();
            event.consume();
        }
    }
}
