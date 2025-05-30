package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.TextShape;

/**
 * {@code ResizeTextCommand} è un comando concreto che implementa il pattern Command.
 * Rappresenta l'azione di ridimensionamento della dimensione del font di una {@link TextShape} nel modello di disegno.
 * <p>
 * Quando il comando viene eseguito tramite il metodo {@code execute()}, la dimensione del font della forma
 * specificata viene aggiornata con la nuova dimensione. Quando viene annullato tramite {@code undo()},
 * la dimensione del font viene ripristinata al suo stato precedente.
 * <p>
 * Questo comando consente di supportare funzionalità di annullamento (undo)
 * nell'applicazione di disegno per le modifiche alla dimensione del font.
 */
public class ResizeTextCommand implements DrawingCommand {

    /**
     * Il modello su cui viene applicato il comando.
     */
    private final DrawingModel model;

    /**
     * La forma testuale la cui dimensione del font deve essere modificata.
     */
    private final TextShape textShape;

    /**
     * La nuova dimensione del font da applicare.
     */
    private final int newFontSize;

    /**
     * La dimensione del font precedente, per l'operazione di undo.
     */
    private int previousFontSize;

    /**
     * Costruisce un nuovo comando per ridimensionare la dimensione del font di una forma testuale.
     *
     * @param model       il modello di disegno che contiene la forma.
     * @param textShape   la {@link TextShape} da ridimensionare.
     * @param newFontSize la nuova dimensione del font.
     */
    public ResizeTextCommand(DrawingModel model, TextShape textShape, int newFontSize) {
        this.model = model;
        this.textShape = textShape;
        this.newFontSize = newFontSize;
    }

    /**
     * Esegue il comando, modificando la dimensione del font della forma.
     * Salva la dimensione del font precedente per l'operazione di undo.
     */
    @Override
    public void execute() {
        this.previousFontSize = textShape.getFontSize();
        model.changeTextFontSize(textShape, newFontSize);
    }

    /**
     * Annulla il comando, ripristinando la dimensione del font precedente della forma.
     */
    @Override
    public void undo() {
        model.changeTextFontSize(textShape, previousFontSize);
    }
}