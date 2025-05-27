package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

public class CopyShapeCommand implements DrawingCommand {
    private final ShapeInterface original;
    private ShapeInterface clipboard;

    public CopyShapeCommand(ShapeInterface original) {
        this.original = original;
    }

    @Override
    public void execute() {
        clipboard = original.duplicate();
    }

    @Override
    public void undo() {
        // nulla da fare: Copia non modifica il modello
    }

    public ShapeInterface getClipboard() {
        return clipboard;
    }
}
