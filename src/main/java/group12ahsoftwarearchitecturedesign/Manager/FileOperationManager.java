package group12ahsoftwarearchitecturedesign.Manager;

import group12ahsoftwarearchitecturedesign.Command.DrawingCommand;
import group12ahsoftwarearchitecturedesign.Command.LoadDrawingCommand;
import group12ahsoftwarearchitecturedesign.Command.NewDrawingCommand;
import group12ahsoftwarearchitecturedesign.Command.SaveCommand;
import group12ahsoftwarearchitecturedesign.DrawingModel;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;

/**
 * La classe {@code FileOperationManager} si occupa della gestione delle operazioni
 * di apertura, salvataggio e creazione di nuovi file di disegno.
 * <p>
 * Incapsula la logica legata ai {@code FileChooser} di JavaFX e utilizza comandi concreti
 * per salvare, caricare o svuotare il modello di disegno.
 */
public class FileOperationManager {

    /**
     * Modello dati contenente le forme da gestire.
     */
    private final DrawingModel model;

    /**
     * Costruttore della classe {@code FileOperationManager}.
     *
     * @param model il modello contenente le forme del disegno
     */
    public FileOperationManager(DrawingModel model) {
        this.model = model;
    }

    /**
     * Tenta di salvare il disegno corrente su file, utilizzando un {@code FileChooser}.
     *
     * @param window la finestra genitore da associare alla finestra di dialogo
     * @return {@code true} se il file è stato salvato con successo, {@code false} altrimenti
     */
    public boolean saveDrawingToFile(Window window) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salva disegno");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File JSON", "*.json"));

        File file = fileChooser.showSaveDialog(window);
        if (file != null && !model.getShapes().isEmpty()) {
            DrawingCommand saveCommand = new SaveCommand(model.getShapes(), file);
            saveCommand.execute();
            return true;
        }
        return false; // file annullato o nessuna forma da salvare
    }

    /**
     * Crea un nuovo disegno, svuotando il modello corrente.
     * <p>
     * L'operazione è eseguita tramite un {@link NewDrawingCommand}.
     */
    public void createNewFile() {
        DrawingCommand newCommand = new NewDrawingCommand(model);
        newCommand.execute();
    }

    /**
     * Apre un file di disegno esistente (.json) selezionato tramite {@code FileChooser},
     * caricando le forme nel modello corrente.
     *
     * @param window la finestra genitore da associare alla finestra di dialogo
     * @return {@code true} se il file è stato aperto correttamente, {@code false} altrimenti
     */
    public boolean openDrawingFromFile(Window window) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Apri File Disegno");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files", "*.json"));

        File selectedFile = fileChooser.showOpenDialog(window);
        if (selectedFile == null || !selectedFile.getName().toLowerCase().endsWith(".json")) {
            return false; // fallimento, il controller mostrerà un alert
        }

        DrawingCommand openCommand = new LoadDrawingCommand(selectedFile, model.getShapes());
        openCommand.execute();
        return true;
    }
}
