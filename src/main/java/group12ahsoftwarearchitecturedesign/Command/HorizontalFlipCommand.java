package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * Comando per eseguire un ribaltamento orizzontale su una forma.
 * <p>
 * Implementa il pattern Command per permettere l'annullamento (undo)
 * dell'operazione di flip orizzontale, memorizzando lo stato precedente della scala sull'asse Y.
 */
public class HorizontalFlipCommand implements DrawingCommand {
    /**
     * La forma su cui applicare il comando.
     */
    private final ShapeInterface shape;

    /**
     * Valore della scala Y precedente al ribaltamento, utile per l'operazione di undo.
     */
    private final double previousScaleY;

    /**
     * Costruttore del comando di ribaltamento orizzontale.
     *
     * @param shape la forma da ribaltare orizzontalmente.
     */
    public HorizontalFlipCommand(ShapeInterface shape) {
        this.shape = shape;
        this.previousScaleY = shape.getScaleY(); // usa interfaccia
    }

    /**
     * Esegue il ribaltamento orizzontale della forma.
     */
    @Override
    public void execute() {
        shape.flipHorizontal();
    }

    /**
     * Annulla il ribaltamento orizzontale, ripristinando la scala Y precedente.
     */
    @Override
    public void undo() {
        shape.setScaleY(previousScaleY);
    }
}
