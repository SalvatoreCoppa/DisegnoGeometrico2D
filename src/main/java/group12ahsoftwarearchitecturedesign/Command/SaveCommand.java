package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.FileManager;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

import java.io.File;
import java.util.List;

public class SaveCommand implements DrawingCommand {
    private final FileManager receiver;
    private final File file;
    private final List<ShapeInterface> shapes;

    public SaveCommand(FileManager receiver, List<ShapeInterface> shapes, File file) {
        this.receiver = receiver;
        this.shapes = shapes;
        this.file = file;
    }

    @Override
    public void execute() {
        receiver.saveToFile(shapes, file);
    }
}

