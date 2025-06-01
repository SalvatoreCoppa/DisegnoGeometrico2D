package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * Comando per cambiare il colore del contorno di una forma.
 * // * Il {@link DrawingModel} è il receiver della modifica.
 */
public class ChangeStrokeColorCommand implements DrawingCommand {

    private final ShapeInterface shapeToModify;
    private final Color newColor;
    private Color oldColor;

    /**
     * Crea un nuovo comando per modificare il colore del bordo (stroke) di una forma.
     *
     * @param shapeToModify la forma di cui modificare il colore del contorno
     * @param newColor      il nuovo colore da applicare
     */
    public ChangeStrokeColorCommand(ShapeInterface shapeToModify, Color newColor) {
        this.shapeToModify = shapeToModify;
        this.newColor = newColor;
    }

    /**
     * Esegue il comando, cambiando il colore del contorno della forma.
     * Memorizza il colore precedente per poter eseguire l'operazione di undo.
     */
    @Override
    public void execute() {
        if (shapeToModify != null) {
            oldColor = shapeToModify.getStrokeColor(); // salva lo stato precedente
            shapeToModify.setStrokeColor(newColor);    // aggiorna stato nel modello (se serve)

            // Aggiorna graficamente
            if (shapeToModify.getNode() instanceof javafx.scene.shape.Shape fxShape) {
                fxShape.setStroke(newColor);
            }
        }
    }

    /**
     * Annulla il comando ripristinando il colore di contorno precedente.
     */
    @Override
    public void undo() {
        if (shapeToModify != null && oldColor != null) {
            shapeToModify.setStrokeColor(oldColor);

            if (shapeToModify.getNode() instanceof javafx.scene.shape.Shape fxShape) {
                fxShape.setStroke(oldColor);
            }
        }
    }

}
