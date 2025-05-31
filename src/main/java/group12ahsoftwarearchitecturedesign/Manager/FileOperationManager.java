package group12ahsoftwarearchitecturedesign.Manager;

import group12ahsoftwarearchitecturedesign.Command.DrawingCommand;
import group12ahsoftwarearchitecturedesign.Command.LoadDrawingCommand;
import group12ahsoftwarearchitecturedesign.Command.NewDrawingCommand;
import group12ahsoftwarearchitecturedesign.Command.SaveCommand;
import group12ahsoftwarearchitecturedesign.DrawingModel;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;

public class FileOperationManager {

    private final DrawingModel model;

    public FileOperationManager(DrawingModel model) {
        this.model = model;
    }

    /**
     * Tenta di salvare il disegno su file.
     * @return true se il salvataggio è avvenuto con successo, false altrimenti.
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

    public void createNewFile() {
        DrawingCommand newCommand = new NewDrawingCommand(model);
        newCommand.execute();
    }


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

    /**
     * Metodo alternativo per test: salva direttamente su un file specificato.
     * @param file File su cui salvare.
     * @return true se il salvataggio è avvenuto con successo, false altrimenti.
     */
    public boolean saveDrawingToFile(File file) {
        if (file != null && !model.getShapes().isEmpty()) {
            DrawingCommand saveCommand = new SaveCommand(model.getShapes(), file);
            saveCommand.execute();
            return true;
        }
        return false; // file nullo o nessuna forma da salvare
    }
}
