package group12ahsoftwarearchitecturedesign.Strategy;

import javafx.scene.paint.Color;

/**
 * Interfaccia che definisce la strategia per il disegno di forme geometriche.
 * Ogni strategia specifica come gestire il clic, il colore del contorno e il colore di riempimento.
 */
public interface DrawingStrategy {

    /**
     * Gestisce il comportamento quando l'utente clicca in una certa posizione.
     *
     * @param x la coordinata orizzontale del clic
     * @param y la coordinata verticale del clic
     */
    void handleClick(double x, double y);

    /**
     * Reimposta lo stato interno della strategia di disegno.
     * Utile per iniziare un nuovo disegno o cancellare lo stato corrente.
     */
    void reset();

    /**
     * Imposta il colore del contorno da utilizzare per la figura da disegnare.
     *
     * @param strokeColor il colore del contorno
     */
    void setStrokeColor(Color strokeColor);

    /**
     * Imposta il colore di riempimento da utilizzare per la figura da disegnare.
     *
     * @param fillColor il colore di riempimento
     */
    void setFillColor(Color fillColor);
}
