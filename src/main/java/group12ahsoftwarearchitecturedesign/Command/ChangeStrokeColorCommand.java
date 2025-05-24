package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

/**
 * Comando per cambiare il colore del contorno di una forma.
// * Il {@link DrawingModel} è il receiver della modifica.
 */
public class ChangeStrokeColorCommand implements DrawingCommand {

    private final DrawingModel model;
    private final ShapeInterface shapeToModify;
    private final Color newColor;
    private Color oldColor;

    /**
     * Crea un nuovo comando per modificare il colore del bordo (stroke) di una forma.
     *
     * @param model          il modello su cui applicare il comando
     * @param shapeToModify  la forma di cui modificare il colore del contorno
     * @param newColor       il nuovo colore da applicare
     */
    public ChangeStrokeColorCommand(DrawingModel model, ShapeInterface shapeToModify, Color newColor) {
        this.model = model;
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
            oldColor = shapeToModify.getStrokeColor();
            model.changeStrokeColor(shapeToModify, newColor);

            if (shapeToModify.getNode() instanceof javafx.scene.shape.Shape fxShape) {
                fxShape.setStroke(newColor); // aggiornamento vista
            }
        }
    }

    /**
     * Annulla il comando ripristinando il colore di contorno precedente.
     */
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
