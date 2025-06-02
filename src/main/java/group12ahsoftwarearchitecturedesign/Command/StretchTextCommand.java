package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.TextShape;
import javafx.scene.Node;

/**
 * {@code StretchTextCommand} applica uno stretching al nodo TextShape modificandone scaleX e scaleY.
 * Questo comando supporta undo per ripristinare le trasformazioni originali.
 */
public class StretchTextCommand implements DrawingCommand {

    private final TextShape textShape;
    private final double newScaleX;
    private final double newScaleY;

    private double oldScaleX;
    private double oldScaleY;

    public StretchTextCommand(TextShape shape, double newScaleX, double newScaleY) {
        this.textShape = shape;
        this.newScaleX = newScaleX;
        this.newScaleY = newScaleY;
    }

    @Override
    public void execute() {
        Node node = textShape.getNode();
        oldScaleX = node.getScaleX();
        oldScaleY = node.getScaleY();

        node.setScaleX(newScaleX);
        node.setScaleY(newScaleY);
    }
    @Override
    public void undo() {
        Node node = textShape.getNode();
        node.setScaleX(oldScaleX); // ripristina lo stato originale
        node.setScaleY(oldScaleY);
    }
}
