package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * Comando per spostare una forma selezionata nell'area di disegno.
 * Il {@link DrawingModel} è il receiver della modifica.
 */
public class MoveShapeCommand implements DrawingCommand {

    private final DrawingModel model;
    private final ShapeInterface shapeToMove;
    private final double dx, dy;
    private double oldX, oldY;

    /**
     * Costruttore del comando di spostamento.
     *
     * @param model       il modello su cui eseguire il comando
     * @param shapeToMove la forma da spostare
     * @param dx          lo spostamento lungo l'asse X
     * @param dy          lo spostamento lungo l'asse Y
     */
    public MoveShapeCommand(DrawingModel model, ShapeInterface shapeToMove, double dx, double dy) {
        this.model = model;
        this.shapeToMove = shapeToMove;
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Esegue lo spostamento della forma nel modello.
     * Salva la posizione originale per poter annullare l'operazione.
     */
    @Override
    public void execute() {
        if (shapeToMove != null) {
            oldX = shapeToMove.getX();
            oldY = shapeToMove.getY();
            model.moveShape(shapeToMove, dx, dy);
        }
    }

    /**
     * Annulla lo spostamento ripristinando la posizione originale della forma.
     */
    @Override
    public void undo() {
        model.setShapePosition(shapeToMove, oldX, oldY);
    }
}
