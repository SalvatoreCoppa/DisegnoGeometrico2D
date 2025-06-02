package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * Comando per portare una forma grafica in primo piano nel modello di disegno.
 * Implementa l'interfaccia DrawingCommand, permettendo l'esecuzione e l'annullamento
 * dell'operazione di modifica dello z-order della forma.
 *
 * <p>Quando viene eseguito, il comando sposta la forma specificata in cima alla lista
 * delle forme nel modello, rendendola visivamente sopra tutte le altre.
 * L'undo riporta la forma alla posizione originale nella lista.</p>
 */
public class BringToFrontCommand implements DrawingCommand {
    private final DrawingModel model;
    private final ShapeInterface shapeBringToFront;
    private int oldIndex;

    /**
     * Costruisce un nuovo comando per portare in primo piano una forma specificata.
     *
     * @param model             il modello di disegno che gestisce la lista delle forme
     * @param shapeBringToFront la forma da portare in primo piano
     */
    public BringToFrontCommand(DrawingModel model, ShapeInterface shapeBringToFront) {
        this.model = model;
        this.shapeBringToFront = shapeBringToFront;
    }

    /**
     * Esegue il comando di portare la forma in primo piano.
     * Salva l'indice attuale della forma per poter effettuare un eventuale undo.
     * Se la forma è presente nel modello, la rimuove dalla sua posizione
     * e la aggiunge in fondo alla lista delle forme, portandola in primo piano.
     */
    public void execute() {
        if (shapeBringToFront != null && model.getShapes().contains(shapeBringToFront)) {
            oldIndex = model.getShapes().indexOf(shapeBringToFront);
            model.bringToFront(shapeBringToFront);
        }
    }

    /**
     * Annulla l'azione di portare la forma in primo piano,
     * riportandola alla posizione originale salvata in oldIndex.
     * Se la forma è presente nel modello, viene rimossa dalla sua posizione attuale
     * e reinserita nella posizione originaria nella lista delle forme.
     */
    public void undo() {
        if (shapeBringToFront != null && model.getShapes().contains(shapeBringToFront)) {
            model.moveToIndex(shapeBringToFront, oldIndex);
        }
    }
}
