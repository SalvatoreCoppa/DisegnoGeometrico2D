package group12ahsoftwarearchitecturedesign.Command;

/**
 * Interfaccia {@code DrawingCommand} che rappresenta un comando astratto eseguibile
 * nel contesto dell'applicazione di disegno.
 * <p>
 * Questa interfaccia fa parte del pattern Command e definisce due operazioni:
 * {@code execute()} per eseguire il comando e {@code undo()} per annullarne gli effetti.
 * <p>
 * L'obiettivo è disaccoppiare l'invocazione di un'azione dalla sua implementazione concreta,
 * permettendo maggiore flessibilità, modularità e supporto per funzionalità come Undo/Redo.
 */
public interface DrawingCommand {

    /**
     * Esegue l'azione associata al comando.
     * Ogni classe concreta deve definire il comportamento di questa operazione.
     */
    void execute();

    /**
     * Annulla l'effetto del comando eseguito.
     * Deve essere implementato per permettere la funzionalità di Undo.
     */
    void undo();
}
