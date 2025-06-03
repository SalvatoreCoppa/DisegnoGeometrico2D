package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * {@code VerticalFlipCommand} è un comando che implementa il pattern Command
 * per eseguire il ribaltamento verticale (flip) di una forma.
 * <p>
 * Quando viene eseguito il comando tramite {@code execute()}, la forma viene ribaltata verticalmente.
 * Il metodo {@code undo()} consente di ripristinare lo stato originale del fattore di scala orizzontale.
 */
public class VerticalFlipCommand implements DrawingCommand {

    /**
     * La forma da ribaltare.
     */
    private final ShapeInterface shape;

    /**
     * Il valore originale di scala orizzontale, usato per annullare l'operazione.
     */
    private final double previousScaleY;

    /**
     * Costruisce un nuovo comando per ribaltare verticalmente una forma.
     *
     * @param shape la forma da ribaltare
     */
    public VerticalFlipCommand(ShapeInterface shape) {
        this.shape = shape;
        this.previousScaleY = shape.getScaleY();
    }

    /**
     * Esegue il ribaltamento verticale della forma.
     */
    @Override
    public void execute() {
        shape.flipVertical();
    }

    /**
     * Annulla il ribaltamento verticale ripristinando il valore originale di scala X.
     */
    @Override
    public void undo() {
        shape.setScaleY(previousScaleY);
    }
}
