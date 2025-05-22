package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.FileManager;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.collections.ObservableList;
import javafx.scene.Node;

import java.io.File;
import java.util.List;

/**
 * Comando per caricare un disegno da file e aggiornare il canvas.
 */
public class LoadDrawingCommand implements DrawingCommand {

    private final File file;
    private final ObservableList<ShapeInterface> Children;

    public LoadDrawingCommand(File file, ObservableList<ShapeInterface> Children) {
        this.file = file;
        this.Children = Children;
    }

    @Override
    public void execute() {
        FileManager fileManager = new FileManager();
        List<ShapeInterface> loadedShapes = fileManager.loadFromFile(file);

        Children.clear();
        Children.addAll(loadedShapes);

    }

    @Override
    public void undo() {

    }
}
