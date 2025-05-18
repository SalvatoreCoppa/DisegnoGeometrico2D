package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;

public class NewDrawingCommand implements DrawingCommand {
    private final DrawingModel model;

    public NewDrawingCommand(DrawingModel model) {
        this.model = model;
    }

    public void execute() {
        model.getShapes().clear();
    }
}
