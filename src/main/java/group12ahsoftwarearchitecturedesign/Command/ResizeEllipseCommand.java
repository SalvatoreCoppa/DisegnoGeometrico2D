package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.EllipseShape;

/**
 * Comando per ridimensionare un'ellisse, aggiornandone il centro e i raggi.
 * <p>
 * Questo comando permette anche di annullare l'operazione (undo),
 * ripristinando i valori originali di centro e raggi.
 */
public class ResizeEllipseCommand implements DrawingCommand {

    /**
     * L'ellisse da ridimensionare.
     */
    private final EllipseShape ellipse;

    /**
     * Nuova coordinata X del centro.
     */
    private final double newCenterX;

    /**
     * Nuova coordinata Y del centro.
     */
    private final double newCenterY;

    /**
     * Nuovo raggio sull'asse X.
     */
    private final double newRadiusX;

    /**
     * Nuovo raggio sull'asse Y.
     */
    private final double newRadiusY;

    /**
     * Coordinata X originale del centro.
     */
    private double oldCenterX;

    /**
     * Coordinata Y originale del centro.
     */
    private double oldCenterY;

    /**
     * Raggio originale sull'asse X.
     */
    private double oldRadiusX;

    /**
     * Raggio originale sull'asse Y.
     */
    private double oldRadiusY;

    /**
     * Costruttore del comando di ridimensionamento per un'ellisse.
     *
     * @param ellipse    l'ellisse da ridimensionare
     * @param newCenterX nuova coordinata X del centro
     * @param newCenterY nuova coordinata Y del centro
     * @param newRadiusX nuovo raggio sull'asse X
     * @param newRadiusY nuovo raggio sull'asse Y
     */
    public ResizeEllipseCommand(EllipseShape ellipse, double newCenterX, double newCenterY, double newRadiusX, double newRadiusY) {
        this.ellipse = ellipse;
        this.newCenterX = newCenterX;
        this.newCenterY = newCenterY;
        this.newRadiusX = newRadiusX;
        this.newRadiusY = newRadiusY;
    }

    /**
     * Esegue il ridimensionamento dell'ellisse, salvando prima i valori originali.
     */
    @Override
    public void execute() {
        oldCenterX = ellipse.getX();
        oldCenterY = ellipse.getY();
        oldRadiusX = ellipse.getRadiusX();
        oldRadiusY = ellipse.getRadiusY();

        ellipse.setX(newCenterX);
        ellipse.setY(newCenterY);
        ellipse.setRadiusX(newRadiusX);
        ellipse.setRadiusY(newRadiusY);
        ellipse.updateNodePosition();
    }

    /**
     * Annulla il ridimensionamento, ripristinando i valori iniziali di centro e raggi.
     */
    @Override
    public void undo() {
        ellipse.setX(oldCenterX);
        ellipse.setY(oldCenterY);
        ellipse.setRadiusX(oldRadiusX);
        ellipse.setRadiusY(oldRadiusY);
        ellipse.updateNodePosition();
    }
}
