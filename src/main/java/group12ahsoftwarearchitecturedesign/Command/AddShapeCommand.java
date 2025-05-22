package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

/**
 * {@code AddShapeCommand} è un comando concreto che implementa il pattern Command.
 * Rappresenta l'azione di aggiunta di una figura geometrica al modello di disegno.
 * <p>
 * Quando il comando viene eseguito tramite il metodo {@code execute()}, la figura
 * specificata viene aggiunta al modello. Quando viene annullato tramite {@code undo()},
 * la figura viene rimossa dal modello.
 * <p>
 * Questo comando consente di supportare funzionalità di annullamento (undo)
 * nell'applicazione di disegno.
 */
public class AddShapeCommand implements DrawingCommand {

    /**
     * Il modello su cui viene applicato il comando.
     */
    private final DrawingModel model;

    /**
     * La figura geometrica da aggiungere o rimuovere.
     */
    private final ShapeInterface shape;

    /**
     * Costruisce un nuovo comando per aggiungere una figura al modello.
     *
     * @param model il modello a cui aggiungere la figura
     * @param shape la figura da aggiungere
     */
    public AddShapeCommand(DrawingModel model, ShapeInterface shape) {
        this.model = model;
        this.shape = shape;
    }

    /**
     * Esegue il comando, aggiungendo la figura al modello.
     */
    @Override
    public void execute() {
        model.addShape(shape);
    }

    /**
     * Annulla il comando, rimuovendo la figura precedentemente aggiunta.
     */
    @Override
    public void undo() {
        model.removeShape(shape);
    }
}
