package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.DrawingCommand;

import java.util.Deque;
import java.util.LinkedList;

/**
 * Gestisce la cronologia dei comandi eseguiti, permettendo operazioni di undo.
 * <p>
 * Utilizza una struttura LIFO per conservare l'ordine dei comandi,
 * permettendo di annullare l'ultimo comando eseguito.
 * </p>
 */
public class CommandHistory {

    /**
     * Stack dei comandi: l'ultimo inserito sarà il primo ad essere rimosso.
     */
    private final Deque<DrawingCommand> history = new LinkedList<>();

    /**
     * Registra un nuovo comando nella cronologia.
     *
     * @param command il comando da aggiungere
     */
    public void push(DrawingCommand command) {
        if (command != null) {
            history.push(command);
        }
    }

    /**
     * Estrae l'ultimo comando dalla cronologia.
     *
     * @return il comando più recente, o {@code null} se lo stack è vuoto
     */
    public DrawingCommand pop() {
        return history.pollFirst(); // null-safe
    }

    /**
     * Verifica se la cronologia è vuota.
     *
     * @return {@code true} se non ci sono comandi registrati
     */
    public boolean isEmpty() {
        return history.isEmpty();
    }

    /**
     * Restituisce il numero di comandi presenti nella cronologia.
     *
     * @return numero di elementi nello stack
     */
    public int size() {
        return history.size();
    }

    /**
     * Svuota completamente la cronologia dei comandi.
     */
    public void clear() {
        history.clear();
    }
}
