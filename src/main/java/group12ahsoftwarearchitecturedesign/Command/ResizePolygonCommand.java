package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.PolygonShape;
import java.util.List;

/**
 * Comando per ridimensionare un poligono, aggiornando i suoi punti.
 */
public class ResizePolygonCommand implements DrawingCommand {

    private final PolygonShape polygon;
    private final List<Double> newPoints;
    private List<Double> oldPoints;

    /**
     * Costruttore del comando di ridimensionamento poligono.
     *
     * @param polygon il poligono da ridimensionare
     * @param newPoints la nuova lista di punti del poligono
     */
    public ResizePolygonCommand(PolygonShape polygon, List<Double> newPoints) {
        this.polygon = polygon;
        this.newPoints = newPoints;
    }

    @Override
    public void execute() {
        oldPoints = polygon.getPoints();

        polygon.setPoints(newPoints);
    }

    @Override
    public void undo() {
        polygon.setPoints(oldPoints);
    }
}