package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.DrawingCommand;

import java.util.Stack;

/**
 * La classe {@code CommandHistory} rappresenta lo stack dei comandi eseguiti,
 * utile per implementare la funzionalità di "Annulla" (Undo) in un'applicazione.
 * <p>
 * Segue il principio LIFO (Last-In, First-Out): l'ultimo comando eseguito
 * sarà il primo a poter essere annullato.
 * <p>
 * Viene utilizzata per memorizzare i comandi che implementano l'interfaccia
 * {@link DrawingCommand}, in modo da poterli ripercorrere a ritroso quando
 * richiesto dall'utente.
 */
public class CommandHistory {

    /**
     * Stack interno che memorizza la sequenza dei comandi eseguiti.
     */
    private final Stack<DrawingCommand> history = new Stack<>();

    /**
     * Aggiunge un comando eseguito in cima allo stack.
     *
     * @param command il comando appena eseguito da memorizzare
     */
    public void push(DrawingCommand command) {
        history.push(command);
    }

    /**
     * Rimuove e restituisce l'ultimo comando eseguito.
     *
     * @return il comando più recente, oppure {@code null} se lo stack è vuoto
     */
    public DrawingCommand pop() {
        return history.isEmpty() ? null : history.pop();
    }

    /**
     * Verifica se lo stack dei comandi è vuoto.
     *
     * @return {@code true} se non ci sono comandi registrati
     */
    public boolean isEmpty() {
        return history.isEmpty();
    }

    public int size() {
        return history.size();
    }
}
