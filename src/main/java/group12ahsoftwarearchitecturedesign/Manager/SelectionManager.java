package group12ahsoftwarearchitecturedesign.Manager;

import group12ahsoftwarearchitecturedesign.Command.*;
import group12ahsoftwarearchitecturedesign.CommandHistory;
import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.LineShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.Shape.TextShape;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.converter.IntegerStringConverter;

import java.io.InputStream;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

/**
 * Gestisce la selezione delle forme nel pannello di disegno,
 * inclusa la visualizzazione del rettangolo di selezione, maniglie di ridimensionamento
 * e menu contestuale per modifiche (colore, cancellazione, copia, ecc.).
 */
public class SelectionManager {

    private final AnchorPane anchorPane;
    private final DrawingModel model;
    private final DrawingManager drawingManager;
    private final CommandHistory commandHistory;
    private final ContextMenu contextMenu = new ContextMenu();
    private final ObjectProperty<ShapeInterface> selectedShapeProperty = new SimpleObjectProperty<>();
    private ShapeInterface clipboard = null;
    private Point2D lastRightClickPosition = new Point2D(0, 0);
    private ResizeManager resizeManager;

    /**
     * Costruttore del SelectionManager.
     *
     * @param anchorPane     pannello principale dove vengono disegnate le forme
     * @param model          modello dei dati che contiene le forme
     * @param drawingManager gestore del disegno corrente
     * @param commandHistory storico dei comandi per supportare undo/redo
     */
    public SelectionManager(AnchorPane anchorPane, DrawingModel model, DrawingManager drawingManager, CommandHistory commandHistory) {
        this.anchorPane = anchorPane;
        this.model = model;
        this.drawingManager = drawingManager;
        this.commandHistory = commandHistory;
    }

    /**
     * Imposta le interazioni di selezione e trascinamento su un nodo.
     *
     * @param node nodo grafico rappresentante una forma
     */
    public void configureShapeSelection(Node node) {
        node.setOnMouseMoved(e -> {
            if (drawingManager.getStrategy() == null) {
                Node target = e.getPickResult().getIntersectedNode();
                if (target != null && target.getId() != null && target.getId().startsWith("resize-")) {
                    node.setCursor(Cursor.DEFAULT);
                } else {
                    node.setCursor(Cursor.MOVE);
                }
            } else {
                node.setCursor(Cursor.DEFAULT);
            }
        });

        node.setOnMouseClicked(e -> {
            if (drawingManager.getStrategy() != null) return;

            if (e.getButton() == MouseButton.SECONDARY) {
                lastRightClickPosition = anchorPane.screenToLocal(e.getScreenX(), e.getScreenY());
                showContextMenu(node, e.getScreenX(), e.getScreenY());
            } else if (e.getButton() == MouseButton.PRIMARY) {
                // Modificato: Chiamata a showSelectionRectangle prima di impostare la selezione
                ShapeInterface shapeObj = model.getShapes().stream()
                        .filter(s -> s.getNode() == node)
                        .findFirst()
                        .orElse(null);
                setSelectedShape(shapeObj); // Imposta la proprietà osservabile
                if (shapeObj != null) {
                    showSelectionRectangle(shapeObj.getNode()); // Mostra il rettangolo per la nuova selezione
                } else {
                    removeSelectionRectangle(); // Rimuove il rettangolo se nessuna forma è selezionata
                }
            }
        });
        enableDrag(node);
    }

    /**
     * Mostra il menu contestuale per una forma selezionata, con le relative azioni.
     *
     * @param shape   nodo su cui è stato fatto clic destro (può essere null)
     * @param screenX coordinata X sullo schermo
     * @param screenY coordinata Y sullo schermo
     */
    private void showContextMenu(Node shape, double screenX, double screenY) {
        contextMenu.hide();
        contextMenu.getItems().clear();

        if (drawingManager.getStrategy() == null) {
            MenuItem pasteItem = makeMenuItem("Incolla forma", "/img/paste.png", () -> {
                if (clipboard != null) {
                    ShapeInterface newShape = clipboard.duplicate();
                    newShape.centerAt(lastRightClickPosition.getX(), lastRightClickPosition.getY());
                    configureShapeSelection(newShape.getNode());
                    DrawingCommand pasteCommand = new PasteShapeCommand(model, newShape);
                    pasteCommand.execute();
                    commandHistory.push(pasteCommand);
                }
            });
            pasteItem.setDisable(clipboard == null);
            contextMenu.getItems().add(pasteItem);

            if (shape != null) {
                ShapeInterface shapeObj = model.getShapes().stream()
                        .filter(s -> s.getNode() == shape)
                        .findFirst()
                        .orElse(null);

                if (shapeObj != null) {
                    MenuItem deleteItem = makeMenuItem("Cancella forma", "/img/delete.png", () -> {
                        DrawingCommand cmd = new DeleteShapeCommand(model, shapeObj);
                        cmd.execute();
                        commandHistory.push(cmd);
                    });

                    MenuItem strokeItem = makeMenuItem("Cambia colore contorno", "/img/bordercolor.png", () -> {
                        Color initial = shapeObj.getStrokeColor();
                        showColorPickerPopup(initial, newColor -> {
                            DrawingCommand cmd = new ChangeStrokeColorCommand(shapeObj, newColor);
                            cmd.execute();
                            commandHistory.push(cmd);
                            if (shape instanceof javafx.scene.shape.Shape s) {
                                s.setStroke(newColor);
                            }
                            configureShapeSelection(shape);
                        }, screenX, screenY);
                    });

                    MenuItem fillItem = makeMenuItem("Cambia colore riempimento", "/img/bucket.png", () -> {
                        Color initial = shapeObj.getFillColor();
                        showColorPickerPopup(initial, newColor -> {
                            DrawingCommand cmd = new ChangeFillColorCommand(shapeObj, newColor);
                            cmd.execute();
                            commandHistory.push(cmd);
                            if (shape instanceof javafx.scene.shape.Shape s) {
                                s.setFill(newColor);
                            }
                            configureShapeSelection(shape);
                        }, screenX, screenY);
                    });
                    fillItem.setDisable(shapeObj instanceof LineShape);

                    MenuItem copyItem = makeMenuItem("Copia forma", "/img/copy.png", () -> {
                        clipboard = shapeObj.duplicate();
                        DrawingCommand cmd = new CopyShapeCommand(shapeObj);
                        cmd.execute();
                    });

                    MenuItem cutItem = makeMenuItem("Taglia forma", "/img/cut.png", () -> {
                        clipboard = shapeObj.duplicate();
                        DrawingCommand cmd = new CutShapeCommand(model, shapeObj);
                        cmd.execute();
                        commandHistory.push(cmd);
                    });

                    MenuItem bringToFrontItem = makeMenuItem("Porta in primo piano", "/img/toFront.png", () -> {
                        DrawingCommand cmd = new BringToFrontCommand(model, shapeObj);
                        cmd.execute();
                        commandHistory.push(cmd);
                    });

                    MenuItem bringToBackItem = makeMenuItem("Manda sullo sfondo", "/img/toBack.png", () -> {
                        DrawingCommand cmd = new BringToBackCommand(model, shapeObj);
                        cmd.execute();
                        commandHistory.push(cmd);
                    });

                    if (shapeObj instanceof TextShape textShape) {
                        MenuItem resizeFontItem = makeMenuItem(
                                "Modifica dimensione caratteri",
                                "/img/changetext.png",
                                () -> openResizeFontDialog(textShape)
                        );
                        contextMenu.getItems().add(resizeFontItem);
                    }

                    contextMenu.getItems().addAll(deleteItem, strokeItem, fillItem, copyItem, cutItem, bringToFrontItem, bringToBackItem);
                }
            }
        }

        contextMenu.show(anchorPane, screenX, screenY);
    }

    /**
     * Crea un oggetto MenuItem con un'icona e azione associata.
     *
     * @param text     etichetta del menu
     * @param iconPath percorso dell'icona
     * @param action   azione da eseguire al clic
     * @return elemento di menu pronto all'uso
     */
    private MenuItem makeMenuItem(String text, String iconPath, Runnable action) {
        InputStream stream = getClass().getResourceAsStream(iconPath);
        ImageView icon;
        if (stream != null) {
            icon = new ImageView(new Image(stream));
        } else {

            icon = new ImageView();
        }
        icon.setFitWidth(16);
        icon.setFitHeight(16);

        MenuItem item = new MenuItem(text, icon);
        item.setOnAction(e -> action.run());
        return item;
    }

    /**
     * Imposta l'handler per la gestione globale dei click sul pannello,
     * utile per nascondere il menu contestuale o deselezionare.
     */
    public void setupContextMenuHandler() {
        anchorPane.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (e.getButton() == MouseButton.PRIMARY || e.getButton() == MouseButton.MIDDLE) {
                contextMenu.hide();
            }
        });

        anchorPane.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                Node clickedNode = e.getPickResult().getIntersectedNode();

                System.out.println("Clicked node: " + clickedNode.getClass());
                boolean clickedOnShape = model.getShapes().stream().anyMatch(shape -> {
                    Node current = clickedNode;
                    while (current != null) {
                        if (current == shape.getNode()) return true;
                        current = current.getParent();
                    }
                    return false;
                });

                if (!clickedOnShape) {
                    System.out.println("→ Click su vuoto: deselezione");
                    setSelectedShape(null);
                }

            } else if (e.getButton() == MouseButton.SECONDARY) {
                lastRightClickPosition = anchorPane.screenToLocal(e.getScreenX(), e.getScreenY());

                Node target = e.getPickResult().getIntersectedNode();

                ShapeInterface shapeObj = model.getShapes().stream()
                        .filter(s -> {
                            Node current = target;
                            while (current != null) {
                                if (current == s.getNode()) return true;
                                current = current.getParent();
                            }
                            return false;
                        })
                        .findFirst()
                        .orElse(null);

                boolean clickedOnShape = shapeObj != null;

                if (drawingManager.getStrategy() != null) {
                    showContextMenu(null, e.getScreenX(), e.getScreenY());
                } else {
                    showContextMenu(clickedOnShape ? shapeObj.getNode() : null, e.getScreenX(), e.getScreenY());
                }
            }
        });
    }


    /**
     * Rimuove il rettangolo di selezione e le maniglie di ridimensionamento.
     */
    public void removeSelectionRectangle() {
        anchorPane.getChildren().removeIf(node ->
                node.getId() != null && (
                        node.getId().equals("selection-rectangle") ||
                                node.getId().startsWith("resize-")
                )
        );
    }

    /**
     * Aggiunge le maniglie di ridimensionamento basandosi sul nodo selezionato.
     *
     * @param shape nodo grafico selezionato
     */
    private void addResizeHandlesFromShape(Node shape) {
        Bounds bounds = shape.getBoundsInParent();
        addResizeHandles(bounds.getMinX(), bounds.getMinY(), bounds.getMaxX(), bounds.getMaxY());
    }

    /**
     * Aggiunge le maniglie di ridimensionamento a una posizione specifica.
     *
     * @param minX x minima
     * @param minY y minima
     * @param maxX x massima
     * @param maxY y massima
     */
    private void addResizeHandles(double minX, double minY, double maxX, double maxY) {
        double centerX = (minX + maxX) / 2;
        double centerY = (minY + maxY) / 2;

        anchorPane.getChildren().addAll(
                createHandle(minX, minY, "resize-top-left"),
                createHandle(centerX, minY, "resize-top"),
                createHandle(maxX, minY, "resize-top-right"),
                createHandle(maxX, centerY, "resize-right"),
                createHandle(maxX, maxY, "resize-bottom-right"),
                createHandle(centerX, maxY, "resize-bottom"),
                createHandle(minX, maxY, "resize-bottom-left"),
                createHandle(minX, centerY, "resize-left")
        );
    }

    /**
     * Mostra il rettangolo di selezione intorno alla forma attualmente selezionata.
     *
     * @param shape nodo della forma selezionata
     */
    private void showSelectionRectangle(Node shape) {
        Bounds bounds = shape.getBoundsInParent();

        // Rimuovi vecchie selezioni e maniglie
        anchorPane.getChildren().removeIf(node ->
                node.getId() != null && (node.getId().equals("selection-rectangle") || node.getId().startsWith("resize-"))
        );

        // Crea nuovo rettangolo di selezione
        Rectangle selectionRect = new Rectangle(bounds.getMinX(), bounds.getMinY(), bounds.getWidth(), bounds.getHeight());
        selectionRect.setStroke(Color.BLACK);
        selectionRect.setStrokeWidth(1.5);
        selectionRect.getStrokeDashArray().addAll(8.0, 4.0);
        selectionRect.setFill(Color.TRANSPARENT);
        selectionRect.setMouseTransparent(true);
        selectionRect.setId("selection-rectangle");
        anchorPane.getChildren().add(selectionRect);

        addResizeHandlesFromShape(selectionRect);

        resizeManager.enableResizeHandles(selectionRect);
    }

    /**
     * Crea un rettangolino (handle) per il ridimensionamento della forma.
     *
     * @param centerX centro X dell'handle
     * @param centerY centro Y dell'handle
     * @param id      identificativo univoco per il tipo di handle
     * @return oggetto Rectangle che rappresenta la maniglia
     */
    private Rectangle createHandle(double centerX, double centerY, String id) {
        double size = 6;
        Rectangle handle = new Rectangle(centerX - size / 2, centerY - size / 2, size, size);
        handle.setFill(Color.WHITE);
        handle.setStroke(Color.BLACK);
        handle.setStrokeWidth(1);
        handle.setId(id);
        handle.setMouseTransparent(false); // Interattive

        switch (id) {
            case "resize-top-left" -> handle.setCursor(Cursor.NW_RESIZE);
            case "resize-top" -> handle.setCursor(Cursor.N_RESIZE);
            case "resize-top-right" -> handle.setCursor(Cursor.NE_RESIZE);
            case "resize-right" -> handle.setCursor(Cursor.E_RESIZE);
            case "resize-bottom-right" -> handle.setCursor(Cursor.SE_RESIZE);
            case "resize-bottom" -> handle.setCursor(Cursor.S_RESIZE);
            case "resize-bottom-left" -> handle.setCursor(Cursor.SW_RESIZE);
            case "resize-left" -> handle.setCursor(Cursor.W_RESIZE);
            default -> handle.setCursor(Cursor.DEFAULT);
        }

        return handle;
    }

    /**
     * Abilita il trascinamento di una forma selezionata tramite il mouse.
     *
     * @param shape nodo grafico della forma
     */
    public void enableDrag(Node shape) {
        final double[] lastMouseX = new double[1];
        final double[] lastMouseY = new double[1];

        shape.setOnMousePressed(event -> {
            if (drawingManager.getStrategy() == null && event.getButton() == MouseButton.PRIMARY) {
                lastMouseX[0] = event.getSceneX();
                lastMouseY[0] = event.getSceneY();
            }
        });

        shape.setOnMouseDragged(event -> {
            if (drawingManager.getStrategy() == null && event.getButton() == MouseButton.PRIMARY) {
                double deltaX = event.getSceneX() - lastMouseX[0];
                double deltaY = event.getSceneY() - lastMouseY[0];

                shape.setTranslateX(shape.getTranslateX() + deltaX);
                shape.setTranslateY(shape.getTranslateY() + deltaY);

                lastMouseX[0] = event.getSceneX();
                lastMouseY[0] = event.getSceneY();


                Rectangle rect = (Rectangle) anchorPane.lookup("#selection-rectangle");
                if (rect != null) {
                    Bounds bounds = shape.getBoundsInParent();
                    rect.setX(bounds.getMinX());
                    rect.setY(bounds.getMinY());
                    rect.setWidth(bounds.getWidth());
                    rect.setHeight(bounds.getHeight());
                }

                anchorPane.getChildren().removeIf(n ->
                        n.getId() != null && n.getId().startsWith("resize-"));
            }
        });

        shape.setOnMouseReleased(event -> {
            if (drawingManager.getStrategy() == null && event.getButton() == MouseButton.PRIMARY) {
                double totalDeltaX = shape.getTranslateX();
                double totalDeltaY = shape.getTranslateY();

                if (totalDeltaX != 0 || totalDeltaY != 0) {
                    var shapeObj = model.getShapes().stream()
                            .filter(s -> s.getNode() == shape)
                            .findFirst()
                            .orElse(null);

                    if (shapeObj != null) {
                        DrawingCommand moveCommand = new MoveShapeCommand(shapeObj, totalDeltaX, totalDeltaY);
                        moveCommand.execute();
                        commandHistory.push(moveCommand);
                    }

                    shape.setTranslateX(0);
                    shape.setTranslateY(0);
                }
            }
        });
    }

    /**
     * Mostra un selettore di colore in popup per cambiare un colore.
     *
     * @param initialColor  colore iniziale
     * @param onColorChosen callback da eseguire con il nuovo colore selezionato
     * @param screenX       coordinata X dello schermo
     * @param screenY       coordinata Y dello schermo
     */
    private void showColorPickerPopup(Color initialColor, Consumer<Color> onColorChosen, double screenX, double screenY) {
        ColorPicker picker = new ColorPicker(initialColor);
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
     * Imposta il gestore delle maniglie di ridimensionamento.
     *
     * @param resizeManager istanza del ResizeManager
     */
    public void setResizeManager(ResizeManager resizeManager) {
        this.resizeManager = resizeManager;
    }

    /**
     * Restituisce la forma attualmente selezionata.
     *
     * @return forma selezionata
     */
    public ShapeInterface getSelectedShape() {
        return selectedShapeProperty.get();
    }

    /**
     * Imposta la forma selezionata e aggiorna la visualizzazione.
     *
     * @param shape nuova forma selezionata
     */
    public void setSelectedShape(ShapeInterface shape) {
        if (selectedShapeProperty.get() == shape) return; // Evita ricorsione infinita

        selectedShapeProperty.set(null); // reset sicuro
        selectedShapeProperty.set(shape);

        if (shape != null) {
            updateSelectionRectangle();
        } else {
            removeSelectionRectangle(); // sicura ora
        }
    }

    /**
     * Aggiorna il rettangolo di selezione in base alla forma attuale.
     */
    public void updateSelectionRectangle() {
        if (selectedShapeProperty.get() != null) {
            showSelectionRectangle(selectedShapeProperty.get().getNode());
        }
    }

    /**
     * Restituisce la proprietà osservabile della forma selezionata.
     *
     * @return proprietà osservabile
     */
    public ObjectProperty<ShapeInterface> selectedShapeProperty() {
        return selectedShapeProperty;
    }

    /**
     * Apre un popup per modificare la dimensione del font di una TextShape.
     *
     * @param textShape forma testuale da modificare
     */
    private void openResizeFontDialog(TextShape textShape) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Modifica dimensione caratteri");
        dialog.setHeaderText("Inserisci una nuova dimensione del font");

        ButtonType okButtonType = new ButtonType("Applica", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        TextField fontSizeField = new TextField(String.valueOf(textShape.getFontSize()));

        UnaryOperator<TextFormatter.Change> integerFilter = change -> {
            String newText = change.getControlNewText();
            return newText.matches("\\d*") ? change : null;
        };
        fontSizeField.setTextFormatter(new TextFormatter<>(new IntegerStringConverter(), textShape.getFontSize(), integerFilter));

        VBox content = new VBox(10, new Label("Nuova dimensione:"), fontSizeField);
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                try {
                    int newSize = Integer.parseInt(fontSizeField.getText());
                    if (newSize >= 8 && newSize <= 72 && newSize != textShape.getFontSize()) {
                        DrawingCommand cmd = new ResizeTextCommand(textShape, newSize);
                        cmd.execute();
                        updateSelectionRectangle();
                        commandHistory.push(cmd);
                    } else {
                        showAlert("Inserisci una dimensione valida tra 8 e 72.");
                    }
                } catch (NumberFormatException ex) {
                    showAlert("Valore non numerico.");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    // === Utility ===

    /**
     * Mostra un alert con un messaggio di errore.
     *
     * @param content testo dell'errore
     */
    private void showAlert(String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Errore");
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void changeFillColor(Color newColor) {
        ShapeInterface selected = getSelectedShape();
        if (selected != null) {
            DrawingCommand cmd = new ChangeFillColorCommand(selected, newColor);
            cmd.execute();
            commandHistory.push(cmd);
            if (selected.getNode() instanceof javafx.scene.shape.Shape s) {
                s.setFill(newColor);
            }
        }
    }

    public void changeStrokeColor(Color newColor) {
        ShapeInterface selected = getSelectedShape();
        if (selected != null) {
            DrawingCommand cmd = new ChangeStrokeColorCommand(selected, newColor);
            cmd.execute();
            commandHistory.push(cmd);
            if (selected.getNode() instanceof javafx.scene.shape.Shape s) {
                s.setStroke(newColor);
            }
        }
    }

}