package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.LineShape;

/**
 * Comando per ridimensionare una linea, aggiornandone le coordinate dei due estremi.
 * <p>
 * Implementa il pattern Command per permettere l'annullamento dell'operazione
 * e il ripristino delle coordinate originali.
 */
public class ResizeLineCommand implements DrawingCommand {

    /**
     * La linea da ridimensionare.
     */
    private final LineShape line;

    /**
     * Nuove coordinate del primo estremo della linea.
     */
    private final double newX1, newY1;

    /**
     * Nuove coordinate del secondo estremo della linea.
     */
    private final double newX2, newY2;

    /**
     * Coordinate originali del primo estremo della linea.
     */
    private double oldX1, oldY1;

    /**
     * Coordinate originali del secondo estremo della linea.
     */
    private double oldX2, oldY2;

    /**
     * Costruttore del comando di ridimensionamento della linea.
     *
     * @param line  la linea da ridimensionare
     * @param newX1 nuova coordinata X del primo estremo
     * @param newY1 nuova coordinata Y del primo estremo
     * @param newX2 nuova coordinata X del secondo estremo
     * @param newY2 nuova coordinata Y del secondo estremo
     */
    public ResizeLineCommand(LineShape line, double newX1, double newY1, double newX2, double newY2) {
        this.line = line;
        this.newX1 = newX1;
        this.newY1 = newY1;
        this.newX2 = newX2;
        this.newY2 = newY2;
    }

    /**
     * Esegue il ridimensionamento della linea,
     * salvando le coordinate originali prima della modifica.
     */
    @Override
    public void execute() {
        oldX1 = line.getX();
        oldY1 = line.getY();
        oldX2 = line.getX2();
        oldY2 = line.getY2();

        line.setX(newX1);
        line.setY(newY1);
        line.setX2(newX2);
        line.setY2(newY2);
        line.updateNodePosition();
    }

    /**
     * Annulla il ridimensionamento della linea,
     * ripristinando le coordinate originali dei due estremi.
     */
    @Override
    public void undo() {
        line.setX(oldX1);
        line.setY(oldY1);
        line.setX2(oldX2);
        line.setY2(oldY2);
        line.updateNodePosition();
    }
}
