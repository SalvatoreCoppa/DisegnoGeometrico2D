package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * Comando per cambiare il colore di riempimento di una forma.
 * Il DrawingModel è il receiver della modifica.
 */
public class ChangeFillColorCommand implements DrawingCommand {

    private final DrawingModel model;
    private final ShapeInterface shapeToModify;
    private final Color newColor;
    private Color oldColor;

    public ChangeFillColorCommand(DrawingModel model, ShapeInterface shape, Color newColor) {
        this.model = model;
        this.shapeToModify = shape;
        this.newColor = newColor;
    }

    @Override
    public void execute() {
        if (shapeToModify != null) {
            oldColor = shapeToModify.getFillColor();
            model.changeFillColor(shapeToModify, newColor);

            // Aggiornamento della vista (JavaFX)
            if (shapeToModify.getNode() instanceof javafx.scene.shape.Shape fxShape) {
                fxShape.setFill(newColor);
            }
        }
    }

    @Override
    public void undo() {
        if (shapeToModify != null && oldColor != null) {
            model.changeFillColor(shapeToModify, oldColor);

            // Ripristina la vista (JavaFX)
            if (shapeToModify.getNode() instanceof javafx.scene.shape.Shape fxShape) {
                fxShape.setFill(oldColor);
            }
        }
    }
}
