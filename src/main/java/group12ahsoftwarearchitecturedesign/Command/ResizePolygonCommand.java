package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.Shape.PolygonShape;

import java.util.List;

/**
 * Comando per ridimensionare un poligono, aggiornando la lista dei suoi punti.
 * <p>
 * Implementa il pattern Command per consentire l'operazione di undo,
 * ripristinando i punti originali del poligono.
 */
public class ResizePolygonCommand implements DrawingCommand {

    /**
     * Il poligono da ridimensionare.
     */
    private final PolygonShape polygon;

    /**
     * Nuova lista di coordinate (X, Y) dei vertici del poligono.
     */
    private final List<Double> newPoints;

    /**
     * Lista originale dei punti, salvata per permettere l'annullamento.
     */
    private List<Double> oldPoints;

    /**
     * Costruttore del comando di ridimensionamento per un poligono.
     *
     * @param polygon   il poligono da ridimensionare
     * @param newPoints la nuova lista di punti del poligono (coordinate X, Y alternate)
     */
    public ResizePolygonCommand(PolygonShape polygon, List<Double> newPoints) {
        this.polygon = polygon;
        this.newPoints = newPoints;
    }

    /**
     * Esegue il ridimensionamento, salvando prima i punti originali
     * e aggiornando il poligono con i nuovi vertici.
     */
    @Override
    public void execute() {
        oldPoints = polygon.getPoints();
        polygon.setPoints(newPoints);
    }

    /**
     * Annulla il ridimensionamento, ripristinando la lista originale dei punti.
     */
    @Override
    public void undo() {
        polygon.setPoints(oldPoints);
    }
}
