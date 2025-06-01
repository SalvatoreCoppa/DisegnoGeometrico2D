package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.CommandHistory;

/**
 * {@code UndoCommand} è un comando concreto che consente di annullare
 * l'ultima operazione eseguita dall'utente.
 *
 * <p>Utilizza la struttura {@link CommandHistory} per accedere all'ultimo comando
 * eseguito e invocarne il metodo {@code undo()}.</p>
 *
 * <p>Questa classe rappresenta l'implementazione dell'operazione di Undo
 * all'interno del pattern Command.</p>
 */
public class UndoCommand implements DrawingCommand {

    /**
     * Riferimento alla cronologia dei comandi eseguiti.
     */
    private final CommandHistory history;

    /**
     * Costruisce un comando di Undo con riferimento alla cronologia dei comandi.
     *
     * @param history la struttura che contiene lo stack dei comandi eseguiti
     */
    public UndoCommand(CommandHistory history) {
        this.history = history;
    }

    /**
     * Esegue il comando di Undo, recuperando l'ultimo comando eseguito
     * dalla cronologia e invocandone il metodo {@code undo()}.
     * Se la cronologia è vuota, non viene eseguita alcuna operazione.
     */
    @Override
    public void execute() {
        DrawingCommand lastCommand = history.pop();
        if (lastCommand != null) {
            System.out.println("➡️ Undoing: " + lastCommand.getClass().getSimpleName());
            lastCommand.undo();
        }
    }


    /**
     * L'operazione di Undo non è annullabile.
     * pertanto questo metodo non esegue alcuna operazione.
     */
    @Override
    public void undo() {
        // Nessuna operazione.
    }
}
