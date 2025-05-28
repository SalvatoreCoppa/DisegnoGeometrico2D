package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * Implementa il comando "Taglia" (Cut), che comporta la copia di una forma negli appunti
 * e la successiva rimozione della forma originale dal modello di disegno.
 * Questo comando è reversibile tramite l'operazione di undo.
 */
public class CutShapeCommand implements DrawingCommand {
    /**
     * Il modello di disegno su cui operare, per la rimozione della forma.
     */
    private final DrawingModel model;
    /**
     * La forma originale da tagliare.
     */
    private final ShapeInterface original;
    /**
     * Una duplicazione della forma originale, che viene memorizzata negli "appunti" interni.
     */
    private ShapeInterface clipboard;
    /**
     * Flag per indicare se il comando è stato eseguito con successo, utile per l'operazione di undo.
     */
    private boolean wasExecuted = false;

    /**
     * Costruisce un nuovo comando di taglio per la forma specificata.
     *
     * @param model    Il {@link DrawingModel} su cui verrà eseguita l'operazione.
     * @param original La {@link ShapeInterface} da tagliare (copiare e rimuovere).
     */
    public CutShapeCommand(DrawingModel model, ShapeInterface original) {
        this.model = model;
        this.original = original;
    }

    /**
     * Esegue il comando di taglio.
     * Se la forma originale esiste nel modello, ne crea una duplicazione per gli appunti
     * e la rimuove dal modello di disegno.
     */
    @Override
    public void execute() {
        if (original != null && model.getShapes().contains(original)) {
            clipboard = original.duplicate();
            model.removeShape(original);
            wasExecuted = true;
        }
    }

    /**
     * Annulla l'esecuzione del comando di taglio.
     * Se il comando è stato precedentemente eseguito con successo e la forma non è più nel modello,
     * aggiunge la forma originale nuovamente al modello.
     */
    @Override
    public void undo() {
        if (wasExecuted && original != null && !model.getShapes().contains(original)) {
            model.addShape(original);
        }
    }

    /**
     * Restituisce la forma che è stata copiata negli appunti durante l'operazione di taglio.
     *
     * @return La {@link ShapeInterface} che rappresenta la copia della forma tagliata.
     */
    public ShapeInterface getClipboard() {
        return clipboard;
    }
}