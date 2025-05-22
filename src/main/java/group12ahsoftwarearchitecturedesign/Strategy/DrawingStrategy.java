package group12ahsoftwarearchitecturedesign.Strategy;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.Node;
import javafx.scene.paint.Color;

import java.util.Optional;

/**
 * Interfaccia che definisce la strategia per il disegno di forme geometriche.
 * Ogni strategia specifica come gestire le azioni del mouse, i colori,
 * e la visualizzazione dell'anteprima durante il disegno.
 */
public interface DrawingStrategy {

    /**
     * Gestisce l'evento di pressione del mouse.
     * In genere inizializza le coordinate iniziali e la figura di anteprima.
     *
     * @param x coordinata X del clic del mouse
     * @param y coordinata Y del clic del mouse
     */
    void onMousePressed(double x, double y);

    /**
     * Gestisce l'evento di trascinamento del mouse.
     * In genere aggiorna la figura di anteprima durante il disegno.
     *
     * @param x coordinata X corrente del mouse
     * @param y coordinata Y corrente del mouse
     */
    void onMouseDragged(double x, double y);

    /**
     * Gestisce l'evento di rilascio del mouse.
     * Crea e restituisce la figura definitiva da aggiungere al modello,
     * oppure restituisce {@code Optional.empty()} se la figura non è valida.
     *
     * @param x coordinata X al rilascio del mouse
     * @param y coordinata Y al rilascio del mouse
     * @return un {@code Optional} contenente la figura da aggiungere, se valida
     */
    Optional<ShapeInterface> onMouseReleased(double x, double y);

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

    /**
     * Restituisce il nodo JavaFX della figura di anteprima (preview) da visualizzare
     * durante il trascinamento del mouse.
     *
     * @return il nodo della figura di anteprima, oppure {@code null} se non presente
     */
    Node getPreviewShape();
}
