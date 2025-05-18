package group12ahsoftwarearchitecturedesign.Command;

/**
 * Interfaccia {@code DrawingCommand} che rappresenta un comando astratto eseguibile
 * nel contesto dell'applicazione di disegno.
 *
 * <p>Questa interfaccia fa parte del pattern Command e definisce un'unica operazione: {@code execute()},
 * che viene implementata da tutte le classi concrete che rappresentano azioni (come nuovo disegno,
 * salvataggio, caricamento, ecc.).</p>
 *
 * <p>L'obiettivo è disaccoppiare l'invocazione di un'azione dalla sua implementazione concreta,
 * permettendo maggiore flessibilità e modularità.</p>
 */
public interface DrawingCommand {

    /**
     * Metodo astratto che rappresenta l'esecuzione del comando.
     * Ogni classe che implementa questa interfaccia dovrà fornire la logica specifica per questo metodo.
     */
    void execute();
}
