package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.TextShape;
import javafx.scene.text.Text;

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
    private final TextShape textShape;

    private final Integer newFontSize; // null se è stretch
    private final Double newScaleX, newScaleY; // null se è cambio font

    private int oldFontSize;
    private double oldScaleX, oldScaleY;

    // Costruttore per modifica fontSize (da dialogo)
    public ResizeTextCommand(TextShape shape, int newFontSize) {
        this.textShape = shape;
        this.newFontSize = newFontSize;
        this.newScaleX = null;
        this.newScaleY = null;
    }

    // Costruttore per stretching (da maniglie)
    public ResizeTextCommand(TextShape shape, double newScaleX, double newScaleY) {
        this.textShape = shape;
        this.newFontSize = null;
        this.newScaleX = newScaleX;
        this.newScaleY = newScaleY;
    }

    @Override
    public void execute() {
        Text node = (Text) textShape.getNode();
        oldFontSize = textShape.getFontSize();
        oldScaleX = node.getScaleX();
        oldScaleY = node.getScaleY();

        if (newFontSize != null) {
            textShape.setFontSize(newFontSize);
            node.setScaleX(1.0);  // resetta stretch
            node.setScaleY(1.0);
        } else {
            node.setScaleX(newScaleX);
            node.setScaleY(newScaleY);
        }
    }

    @Override
    public void undo() {
        Text node = (Text) textShape.getNode();
        textShape.setFontSize(oldFontSize);
        node.setScaleX(oldScaleX);
        node.setScaleY(oldScaleY);
    }
}