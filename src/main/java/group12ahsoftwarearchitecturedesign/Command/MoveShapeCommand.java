package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * Comando per spostare una forma di una certa distanza sugli assi X e Y.
 * <p>
 * Implementa il pattern Command per consentire l'annullamento (undo) dello spostamento,
 * memorizzando la posizione precedente della forma.
 */
public class MoveShapeCommand implements DrawingCommand {

    /**
     * La forma da spostare.
     */
    private final ShapeInterface shapeToMove;

    /**
     * Distanza da spostare lungo l'asse X.
     */
    private final double dx;

    /**
     * Distanza da spostare lungo l'asse Y.
     */
    private final double dy;

    /**
     * Posizione X originale della forma, usata per annullare lo spostamento.
     */
    private double oldX;

    /**
     * Posizione Y originale della forma, usata per annullare lo spostamento.
     */
    private double oldY;

    /**
     * Costruttore del comando di spostamento.
     *
     * @param shapeToMove la forma da spostare
     * @param dx          la distanza da spostare lungo l'asse X
     * @param dy          la distanza da spostare lungo l'asse Y
     */
    public MoveShapeCommand(ShapeInterface shapeToMove, double dx, double dy) {
        this.shapeToMove = shapeToMove;
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Esegue lo spostamento della forma, memorizzando la posizione originale.
     */
    @Override
    public void execute() {
        if (shapeToMove != null) {
            oldX = shapeToMove.getX();
            oldY = shapeToMove.getY();
            shapeToMove.move(dx, dy); // Sposta la forma
        }
    }

    /**
     * Annulla lo spostamento della forma, ripristinando la posizione precedente.
     */
    @Override
    public void undo() {
        shapeToMove.setPosition(oldX, oldY); // Ripristina la posizione originale
    }
}
