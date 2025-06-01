package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.PolygonShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

import java.util.List;

/**
 * La classe {@code PolygonCreator} è una factory per la creazione di oggetti {@code PolygonShape}.
 * <p>
 * Implementa l'interfaccia {@code ShapeCreator} e fornisce un metodo specifico
 * per istanziare poligoni arbitrari definiti da una lista di punti.
 * </p>
 *
 * <p>
 * Ogni punto è rappresentato da due valori {@code double}, ovvero le coordinate X e Y.
 * Il numero totale di valori nella lista deve quindi essere pari.
 * </p>
 *
 * <p>
 * Il metodo {@code createShape} standard è non implementato in questa classe
 * poiché la creazione di un poligono richiede una lista di punti arbitraria,
 * non due sole coordinate.
 * </p>
 *
 * @author Group12
 * @see ShapeCreator
 * @see PolygonShape
 */
public class PolygonCreator implements ShapeCreator {

    /**
     * Crea un oggetto {@code PolygonShape} dato un insieme di punti e colori.
     *
     * @param points      lista dei punti che definiscono il poligono.
     *                    Ogni coppia di valori rappresenta le coordinate X e Y di un vertice.
     * @param strokeColor colore del contorno del poligono
     * @param fillColor   colore di riempimento del poligono
     * @return una nuova istanza di {@code PolygonShape}
     */
    public ShapeInterface createPolygonShape(List<Double> points, Color strokeColor, Color fillColor) {
        return new PolygonShape(points, strokeColor, fillColor);
    }

    /**
     * Metodo non implementato per la creazione generica con due coppie di coordinate.
     * <p>
     * La creazione di un poligono richiede un insieme più ampio e arbitrario di punti,
     * quindi questo metodo restituisce {@code null}.
     * </p>
     *
     * @param x1          coordinata X del primo punto (ignorata)
     * @param y1          coordinata Y del primo punto (ignorata)
     * @param x2          coordinata X del secondo punto (ignorata)
     * @param y2          coordinata Y del secondo punto (ignorata)
     * @param strokeColor colore del contorno (ignorato)
     * @param fillColor   colore di riempimento (ignorato)
     * @return sempre {@code null}
     */
    @Override
    public ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor) {
        return null;
    }
}
