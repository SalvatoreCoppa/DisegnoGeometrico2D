package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.FileManager;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

import java.io.File;
import java.util.List;

/**
 * La classe {@code SaveCommand} implementa il comando per salvare il disegno corrente su file.
 *
 * <p>Questo comando delega al {@link FileManager} (il *receiver*) la responsabilità di serializzare
 * e scrivere su disco la lista di forme attualmente presenti nel disegno.</p>
 *
 * <p>Fa parte del pattern Command, in cui ogni azione è incapsulata in una classe dedicata.</p>
 */
public class SaveCommand implements DrawingCommand {

    /**
     * Il ricevitore responsabile della logica di salvataggio su file.
     */
    private final FileManager receiver;

    /**
     * Il file su cui salvare le forme.
     */
    private final File file;

    /**
     * La lista delle forme da salvare.
     */
    private final List<ShapeInterface> shapes;

    /**
     * Costruttore del comando di salvataggio.
     *
     * @param shapes La lista delle forme da salvare.
     * @param file   Il file di destinazione in cui scrivere i dati.
     */
    public SaveCommand(List<ShapeInterface> shapes, File file) {
        this.receiver = new FileManager();
        this.shapes = shapes;
        this.file = file;
    }

    /**
     * Esegue il comando di salvataggio, chiamando il metodo {@code saveToFile()} sul {@code FileManager}.
     */
    @Override
    public void execute() {
        receiver.saveToFile(shapes, file);
    }

    /**
     * Il comando di salvataggio non è annullabile,
     * pertanto questo metodo non esegue alcuna operazione.
     */
    @Override
    public void undo() {
        // Nessuna operazione
    }


}
