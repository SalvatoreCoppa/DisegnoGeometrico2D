package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.Shape.TextShape;
import javafx.scene.paint.Color;

/**
 * {@code TextCreator} è una classe concreta che implementa l'interfaccia {@link ShapeCreator}.
 *
 * <p>Si occupa della creazione di nuove istanze di {@link TextShape}, rappresentanti elementi di testo
 * posizionati nell'area di disegno.</p>
 *
 * <p>Fa parte del pattern <strong>Factory Method</strong>.</p>
 */
public class TextCreator implements ShapeCreator {

    // Campi interni per content e fontSize, con valori di default
    private String content = "Testo di default"; // Puoi impostare un testo predefinito
    private int fontSize = 16; // Puoi impostare una dimensione predefinita

    /**
     * Costruttore di default.
     * I valori di content e fontSize sono inizializzati ai default specificati sopra.
     * Possono essere modificati tramite i setter prima di chiamare createShape.
     */
    public TextCreator() {
        // Nessuna logica specifica nel costruttore per questo approccio.
        // I campi 'content' e 'fontSize' sono già inizializzati.
    }

    // Getter e Setter per content e fontSize, che il DrawingController utilizzerà
    public void setContent(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
    }

    public int getFontSize() {
        return fontSize;
    }


    @Override
    public ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor) {
        // Il testo e la dimensione del font vengono presi dalle variabili di istanza
        // di questa classe, che si presume siano state impostate prima della chiamata.
        return new TextShape(content, x1, y1, fontSize, strokeColor);
    }
}