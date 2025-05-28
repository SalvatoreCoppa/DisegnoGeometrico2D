package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.DrawingModel;
import group12ahsoftwarearchitecturedesign.Shape.EllipseShape;

/**
 * Implementa un comando per ridimensionare una forma ellittica nel modello di disegno.
 * Questo comando permette di modificare i raggi X e Y di un'ellisse.
 * Registra le dimensioni originali dell'ellisse prima di applicare le nuove,
 * consentendo di annullare l'operazione di ridimensionamento.
 */
public class ResizeEllipseCommand implements DrawingCommand {
    /**
     * Il modello di disegno su cui verrà eseguita l'operazione di ridimensionamento.
     */
    private final DrawingModel model;
    /**
     * La forma ellittica da modificare.
     */
    private final EllipseShape EllipseToModify;
    /**
     * Il nuovo raggio X da applicare all'ellisse.
     */
    private final double newRadiusX;
    /**
     * Il nuovo raggio Y da applicare all'ellisse.
     */
    private final double newRadiusY;
    /**
     * Il raggio X originale dell'ellisse prima dell'esecuzione del comando, utilizzato per l'undo.
     */
    private double oldRadiusX;
    /**
     * Il raggio Y originale dell'ellisse prima dell'esecuzione del comando, utilizzato per l'undo.
     */
    private double oldRadiusY;

    /**
     * Costruisce un nuovo comando per ridimensionare un'ellisse.
     *
     * @param model         Il {@link DrawingModel} contenente l'ellisse.
     * @param shapeToModify La {@link EllipseShape} che deve essere ridimensionata.
     * @param newRadiusX    Il nuovo raggio X desiderato per l'ellisse.
     * @param newRadiusY    Il nuovo raggio Y desiderato per l'ellisse.
     */
    public ResizeEllipseCommand(DrawingModel model, EllipseShape shapeToModify, double newRadiusX, double newRadiusY) {
        this.model = model;
        this.EllipseToModify = shapeToModify;
        this.newRadiusX = newRadiusX;
        this.newRadiusY = newRadiusY;
    }

    /**
     * Esegue il comando di ridimensionamento dell'ellisse.
     * Memorizza i raggi X e Y correnti dell'ellisse come valori "old" e poi aggiorna
     * le dimensioni dell'ellisse nel modello con i valori {@code newRadiusX} e {@code newRadiusY}.
     */
    @Override
    public void execute() {
        oldRadiusX = EllipseToModify.getRadiusX();
        oldRadiusY = EllipseToModify.getRadiusY();
        model.changeEllipseSize(EllipseToModify, newRadiusX, newRadiusY);
    }

    /**
     * Annulla l'esecuzione del comando di ridimensionamento dell'ellisse.
     * Ripristina i raggi X e Y dell'ellisse ai valori {@code oldRadiusX} e {@code oldRadiusY}
     * che erano stati memorizzati prima dell'esecuzione del comando.
     */
    @Override
    public void undo() {
        model.changeEllipseSize(EllipseToModify, oldRadiusX, oldRadiusY);
    }
}