package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.RectShape;

/**
 * Comando per ridimensionare un rettangolo, aggiornando la posizione e le dimensioni.
 * <p>
 * Implementa il pattern Command per consentire l'annullamento (undo)
 * dell'operazione di ridimensionamento, ripristinando i valori originali.
 */
public class ResizeRectangleCommand implements DrawingCommand {

    /**
     * Il rettangolo da ridimensionare.
     */
    private final RectShape rectangle;

    /**
     * Nuova coordinata X dell'angolo superiore sinistro.
     */
    private final double newX;

    /**
     * Nuova coordinata Y dell'angolo superiore sinistro.
     */
    private final double newY;

    /**
     * Nuova larghezza del rettangolo.
     */
    private final double newWidth;

    /**
     * Nuova altezza del rettangolo.
     */
    private final double newHeight;

    /**
     * Coordinate e dimensioni originali, usate per l'undo.
     */
    private double oldX, oldY, oldWidth, oldHeight;

    /**
     * Costruttore del comando di ridimensionamento per un rettangolo.
     *
     * @param rectangle il rettangolo da ridimensionare
     * @param newX      nuova coordinata X
     * @param newY      nuova coordinata Y
     * @param newWidth  nuova larghezza
     * @param newHeight nuova altezza
     */
    public ResizeRectangleCommand(RectShape rectangle, double newX, double newY, double newWidth, double newHeight) {
        this.rectangle = rectangle;
        this.newX = newX;
        this.newY = newY;
        this.newWidth = newWidth;
        this.newHeight = newHeight;
    }

    /**
     * Esegue il ridimensionamento del rettangolo,
     * salvando i valori originali prima dell'aggiornamento.
     */
    @Override
    public void execute() {
        oldX = rectangle.getX();
        oldY = rectangle.getY();
        oldWidth = rectangle.getWidth();
        oldHeight = rectangle.getHeight();

        rectangle.setX(newX);
        rectangle.setY(newY);
        rectangle.setWidth(newWidth);
        rectangle.setHeight(newHeight);
        rectangle.updateNodePosition();
    }

    /**
     * Annulla il ridimensionamento,
     * ripristinando posizione e dimensioni originali del rettangolo.
     */
    @Override
    public void undo() {
        rectangle.setX(oldX);
        rectangle.setY(oldY);
        rectangle.setWidth(oldWidth);
        rectangle.setHeight(oldHeight);
        rectangle.updateNodePosition();
    }
}
