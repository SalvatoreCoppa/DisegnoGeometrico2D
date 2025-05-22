package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;

/**
 * La classe {@code NewDrawingCommand} implementa il comando per creare un nuovo disegno.
 * <p>
 * All'esecuzione, questo comando svuota la lista di forme nel {@link DrawingModel},
 * cancellando quindi tutti gli elementi presenti nel disegno corrente.
 * <p>
 * Fa parte del pattern Command, in cui ogni azione è incapsulata in una classe separata.
 */
public class NewDrawingCommand implements DrawingCommand {
    /**
     * Il modello dei dati che rappresenta il disegno.
     */
    private final DrawingModel model;

    /**
     * Costruttore del comando.
     *
     * @param model Il modello dati su cui operare (contenente le forme disegnate).
     */
    public NewDrawingCommand(DrawingModel model) {
        this.model = model;
    }

    /**
     * Esegue il comando: cancella tutte le forme dal disegno attuale.
     */
    public void execute() {
        model.getShapes().clear();
    }

    /**
     * Il comando "Nuovo disegno" non è annullabile, quindi questo metodo è vuoto.
     */
    @Override
    public void undo() {
        // Nessuna operazione
    }

}
