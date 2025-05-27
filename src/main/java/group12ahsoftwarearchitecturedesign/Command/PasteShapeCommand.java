package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * Implementa il comando per incollare una forma nel modello di disegno.
 * Questo comando aggiunge una nuova istanza (copia) della forma specificata al modello.
 * È un comando reversibile, permettendo di annullare l'operazione di incollaggio.
 */
public class PasteShapeCommand implements DrawingCommand {

    /**
     * Il modello di disegno su cui verrà eseguita l'operazione di incollaggio.
     */
    private final DrawingModel model;
    /**
     * La forma da incollare nel modello. Questa dovrebbe essere una nuova istanza
     * (una copia) della forma originale copiata o tagliata.
     */
    private final ShapeInterface shapeToPaste;

    /**
     * Costruisce un nuovo comando di incollaggio.
     *
     * @param model        Il {@link DrawingModel} a cui aggiungere la forma.
     * @param shapeToPaste La {@link ShapeInterface} da incollare.
     */
    public PasteShapeCommand(DrawingModel model, ShapeInterface shapeToPaste) {
        this.model = model;
        this.shapeToPaste = shapeToPaste;
    }

    /**
     * Esegue il comando di incollaggio.
     * Aggiunge la {@code shapeToPaste} alla lista delle forme gestite dal modello.
     */
    @Override
    public void execute() {
        model.addShape(shapeToPaste);
    }

    /**
     * Annulla l'esecuzione del comando di incollaggio.
     * Rimuove la {@code shapeToPaste} dalla lista delle forme gestite dal modello,
     * ripristinando lo stato precedente all'operazione di incollaggio.
     */
    @Override
    public void undo() {
        model.removeShape(shapeToPaste);
    }
}