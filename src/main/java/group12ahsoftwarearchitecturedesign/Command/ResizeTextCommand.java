package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.TextShape;
import javafx.scene.text.Text;

/**
 * {@code ResizeTextCommand} è un comando concreto che implementa il pattern Command.
 * <p>
 * Rappresenta l'azione di modifica delle dimensioni del testo {@link TextShape},
 * sia tramite cambiamento diretto della dimensione del font (fontSize),
 * sia tramite ridimensionamento (scaling) orizzontale e verticale.
 * <p>
 * Supporta l'operazione di annullamento (undo) ripristinando il font e le trasformazioni di scala precedenti.
 */
public class ResizeTextCommand implements DrawingCommand {

    /**
     * Riferimento alla forma di testo da modificare.
     */
    private final TextShape textShape;

    /**
     * Nuova dimensione del font, se specificata (null se è uno stretching).
     */
    private final Integer newFontSize;

    /**
     * Nuovo fattore di scala orizzontale, se specificato (null se è cambio font).
     */
    private final Double newScaleX;

    /**
     * Nuovo fattore di scala verticale, se specificato (null se è cambio font).
     */
    private final Double newScaleY;

    /**
     * Dimensione originale del font, usata per l'undo.
     */
    private int oldFontSize;

    /**
     * Scala originale (X e Y), usate per l'undo.
     */
    private double oldScaleX, oldScaleY;

    /**
     * Costruttore per modificare la dimensione del font (tipicamente da una finestra di dialogo).
     *
     * @param shape       la forma di testo da modificare
     * @param newFontSize la nuova dimensione del font
     */
    public ResizeTextCommand(TextShape shape, int newFontSize) {
        this.textShape = shape;
        this.newFontSize = newFontSize;
        this.newScaleX = null;
        this.newScaleY = null;
    }

    /**
     * Costruttore per applicare uno stretching (ridimensionamento tramite maniglie).
     *
     * @param shape     la forma di testo da scalare
     * @param newScaleX il nuovo fattore di scala orizzontale
     * @param newScaleY il nuovo fattore di scala verticale
     */
    public ResizeTextCommand(TextShape shape, double newScaleX, double newScaleY) {
        this.textShape = shape;
        this.newFontSize = null;
        this.newScaleX = newScaleX;
        this.newScaleY = newScaleY;
    }

    /**
     * Esegue il comando di ridimensionamento.
     * <ul>
     *     <li>Se è stato specificato un nuovo fontSize, imposta la nuova dimensione e resetta lo scaling.</li>
     *     <li>Altrimenti applica la nuova scala (stretch).</li>
     * </ul>
     */
    @Override
    public void execute() {
        Text node = (Text) textShape.getNode();
        oldFontSize = textShape.getFontSize();
        oldScaleX = node.getScaleX();
        oldScaleY = node.getScaleY();

        if (newFontSize != null) {
            textShape.setFontSize(newFontSize);
            node.setScaleX(1.0);
            node.setScaleY(1.0);
        } else {
            node.setScaleX(newScaleX);
            node.setScaleY(newScaleY);
        }
    }

    /**
     * Annulla l'operazione di ridimensionamento, ripristinando la dimensione del font
     * e/o i valori originali di scala.
     */
    @Override
    public void undo() {
        Text node = (Text) textShape.getNode();
        textShape.setFontSize(oldFontSize);
        node.setScaleX(oldScaleX);
        node.setScaleY(oldScaleY);
    }
}
