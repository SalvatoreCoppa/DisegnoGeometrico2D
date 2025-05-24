package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * Comando per cambiare il colore del contorno di una forma.
 * Il DrawingModel è il receiver della modifica.
 */
public class ChangeStrokeColorCommand implements DrawingCommand {

    private final DrawingModel model;
    private final ShapeInterface shapeToModify;
    private final Color newColor;
    private Color oldColor;

    public ChangeStrokeColorCommand(DrawingModel model, ShapeInterface shapeToModify, Color newColor) {
        this.model = model;
        this.shapeToModify = shapeToModify;
        this.newColor = newColor;
    }

    @Override
    public void execute() {
        if (shapeToModify != null) {
            oldColor = shapeToModify.getStrokeColor();
            model.changeStrokeColor(shapeToModify, newColor);

            if (shapeToModify.getNode() instanceof javafx.scene.shape.Shape fxShape) {
                fxShape.setStroke(newColor); // aggiornamento vista
            }
        }
    }

    @Override
    public void undo() {
        if (shapeToModify != null && oldColor != null) {
            model.changeStrokeColor(shapeToModify, oldColor);

            if (shapeToModify.getNode() instanceof javafx.scene.shape.Shape fxShape) {
                fxShape.setStroke(oldColor); // aggiornamento vista
            }
        }
    }

}
