package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * {@code RotateCommand} è un comando che implementa il pattern Command
 * per applicare una rotazione a una forma.
 * <p>
 * Permette di ruotare un oggetto che implementa {@link ShapeInterface}
 * da un angolo iniziale a uno nuovo. Supporta l’operazione di annullamento (undo),
 * ripristinando l’angolo originale.
 */
public class RotateCommand implements DrawingCommand {

    /** La forma da ruotare. */
    private final ShapeInterface shape;

    /** L'angolo originale della forma, usato per l'undo. */
    private final double oldAngle;

    /** Il nuovo angolo da applicare alla forma. */
    private final double newAngle;

    /**
     * Costruttore del comando di rotazione.
     *
     * @param shape la forma da ruotare
     * @param oldAngle l'angolo precedente alla rotazione
     * @param newAngle il nuovo angolo da applicare
     */
    public RotateCommand(ShapeInterface shape, double oldAngle, double newAngle) {
        this.shape = shape;
        this.oldAngle = oldAngle;
        this.newAngle = newAngle;
    }

    /**
     * Applica la nuova rotazione alla forma.
     */
    @Override
    public void execute() {
        shape.setRotation(newAngle);
    }

    /**
     * Ripristina la rotazione originale della forma.
     */
    @Override
    public void undo() {
        shape.setRotation(oldAngle);
    }
}
