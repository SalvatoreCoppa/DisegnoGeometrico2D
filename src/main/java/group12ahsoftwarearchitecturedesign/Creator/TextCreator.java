package group12ahsoftwarearchitecturedesign.Creator;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.Shape.TextShape;
import javafx.scene.paint.Color;

/**
 * {@code TextCreator} è una classe concreta che implementa l'interfaccia {@link ShapeCreator}.
 * <p>
 * Si occupa della creazione di nuove istanze di {@link TextShape}, che rappresentano
 * elementi di testo posizionabili nell'area di disegno.
 * <p>
 * Questa classe fa parte del pattern <strong>Factory Method</strong>, permettendo di astrarre
 * la creazione delle forme testuali dall'utilizzo specifico delle loro implementazioni.
 */
public class TextCreator implements ShapeCreator {

    /**
     * Contenuto testuale da visualizzare nella forma {@code TextShape}.
     */
    private String content = "Testo di default";

    /**
     * Dimensione del font per la forma {@code TextShape}.
     */
    private int fontSize = 16;

    /**
     * Costruttore di default.
     * <p>
     * I valori predefiniti per {@code content} e {@code fontSize} possono essere modificati
     * tramite i rispettivi setter prima della chiamata a {@link #createShape(double, double, double, double, Color, Color)}.
     */
    public TextCreator() {
        // Nessuna inizializzazione aggiuntiva necessaria.
    }

    /**
     * Restituisce il contenuto testuale attualmente impostato.
     *
     * @return il testo da visualizzare
     */
    public String getContent() {
        return content;
    }

    /**
     * Imposta il contenuto testuale da utilizzare nella forma creata.
     *
     * @param content il testo da visualizzare
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Restituisce la dimensione del font attualmente impostata.
     *
     * @return la dimensione del font
     */
    public int getFontSize() {
        return fontSize;
    }

    /**
     * Imposta la dimensione del font da utilizzare nella forma creata.
     *
     * @param fontSize la dimensione del font
     */
    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
    }

    /**
     * Crea una nuova istanza di {@link TextShape} con le coordinate specificate e lo stile indicato.
     * <p>
     * Le coordinate {@code x1} e {@code y1} rappresentano la posizione iniziale del testo.
     * Le coordinate {@code x2} e {@code y2} non sono utilizzate in questa implementazione ma sono richieste
     * dall'interfaccia per uniformità con altri tipi di forme.
     *
     * @param x1          coordinata X del punto iniziale
     * @param y1          coordinata Y del punto iniziale
     * @param x2          ignorato
     * @param y2          ignorato
     * @param strokeColor colore del bordo del testo
     * @param fillColor   ignorato (non applicabile al testo)
     * @return una nuova istanza di {@code TextShape}
     */
    @Override
    public ShapeInterface createShape(double x1, double y1, double x2, double y2, Color strokeColor, Color fillColor) {
        return new TextShape(content, x1, y1, fontSize, strokeColor);
    }
}
