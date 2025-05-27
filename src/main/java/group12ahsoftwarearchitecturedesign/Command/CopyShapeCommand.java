package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * Implementa il comando di copia di una forma.
 * Questo comando, quando eseguito, crea una duplicazione della forma originale
 * e la memorizza in una variabile temporanea (clipboard interna).
 * Non modifica direttamente il modello di disegno, quindi l'operazione di undo
 * non ha effetto.
 */
public class CopyShapeCommand implements DrawingCommand {
    /**
     * La forma originale da copiare.
     */
    private final ShapeInterface original;
    /**
     * La forma duplicata, che viene memorizzata negli "appunti" interni.
     */
    private ShapeInterface clipboard;

    /**
     * Costruisce un nuovo comando di copia per la forma specificata.
     *
     * @param original La {@code ShapeInterface} da cui creare la copia.
     */
    public CopyShapeCommand(ShapeInterface original) {
        this.original = original;
    }

    /**
     * Esegue il comando di copia.
     * Ciò implica la creazione di una duplicazione della forma {@code original}
     * e l'assegnazione di questa copia alla variabile {@code clipboard}.
     */
    @Override
    public void execute() {
        clipboard = original.duplicate();
    }

    /**
     * Annulla l'esecuzione del comando di copia.
     * Dato che il comando di copia non modifica lo stato del modello di disegno (non aggiunge o rimuove forme),
     * questo metodo non esegue alcuna operazione.
     */
    @Override
    public void undo() {
        // nulla da fare: Copia non modifica il modello
    }

    /**
     * Restituisce la forma che è stata copiata negli appunti.
     *
     * @return La {@code ShapeInterface} che rappresenta la copia della forma originale.
     */
    public ShapeInterface getClipboard() {
        return clipboard;
    }
}