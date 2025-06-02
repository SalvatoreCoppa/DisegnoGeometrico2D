package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.TextShape;

/**
 * {@code ResizeTextCommand} è un comando che implementa il pattern Command,
 * permettendo di modificare la dimensione del font di una {@link TextShape}.
 * È pensato per essere usato esclusivamente da un menu contestuale.
 */
public class ResizeTextCommand implements DrawingCommand {

    private final TextShape textShape;
    private final int newFontSize;

    private int oldFontSize;

    /**
     * Costruttore per il comando di resize del testo.
     *
     * @param shape        la TextShape da modificare
     * @param newFontSize  la nuova dimensione del font
     */
    public ResizeTextCommand(TextShape shape, int newFontSize) {
        this.textShape = shape;
        this.newFontSize = newFontSize;
    }

    /**
     * Esegue il comando modificando la dimensione del font.
     */
    @Override
    public void execute() {
        oldFontSize = textShape.getFontSize();
        textShape.setFontSize(newFontSize);
    }

    /**
     * Annulla il comando ripristinando la dimensione precedente del font.
     */
    @Override
    public void undo() {
        textShape.setFontSize(oldFontSize);
    }
}
