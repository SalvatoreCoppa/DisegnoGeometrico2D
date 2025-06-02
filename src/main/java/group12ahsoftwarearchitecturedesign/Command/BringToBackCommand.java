package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * Comando che consente di portare una forma in fondo alla lista di disegno
 * (ossia la rende la prima ad essere disegnata, quindi dietro le altre).
 * Implementa l'interfaccia {@code DrawingCommand} per supportare l'operazione undo.
 */
public class BringToBackCommand implements DrawingCommand {
    private final DrawingModel model;
    private final ShapeInterface shapeBringToBack;
    private int oldIndex;

    /**
     * Costruttore del comando.
     *
     * @param model            il modello di disegno che gestisce le forme
     * @param shapeBringToBack la forma da spostare in fondo alla lista
     */
    public BringToBackCommand(DrawingModel model, ShapeInterface shapeBringToBack) {
        this.model = model;
        this.shapeBringToBack = shapeBringToBack;
    }

    /**
     * Esegue il comando: porta la forma indicata in fondo alla lista del modello.
     * Salva anche la posizione originale per consentire l'annullamento.
     */
    @Override
    public void execute() {
        if (shapeBringToBack != null && model.getShapes().contains(shapeBringToBack)) {
            oldIndex = model.getShapes().indexOf(shapeBringToBack);
            if (oldIndex > 0) {
                model.bringToBack(shapeBringToBack);
            }
        }
    }

    /**
     * Annulla il comando, riportando la forma alla sua posizione originale.
     */
    @Override
    public void undo() {
        if (shapeBringToBack != null && model.getShapes().contains(shapeBringToBack)) {
            model.moveToIndex(shapeBringToBack, oldIndex);
        }
    }
}
