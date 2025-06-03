// TextStrategy.java
package group12ahsoftwarearchitecturedesign.Strategy;

import group12ahsoftwarearchitecturedesign.Creator.TextCreator;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.Optional;

/**
 * Strategia per il disegno di testi. Quando l'utente clicca nell'area di disegno,
 * viene inserito un oggetto {@link group12ahsoftwarearchitecturedesign.Shape.TextShape}
 * con il contenuto e la dimensione correnti forniti dal {@link TextCreator} associato.
 *
 * <p>Questa strategia gestisce la visualizzazione di un'anteprima del testo durante il click
 * e delega la creazione finale della {@code TextShape} al {@code TextCreator}.</p>
 *
 * <p>Funziona principalmente con un evento di click del mouse, non richiedendo un trascinamento significativo.</p>
 */
public class TextStrategy implements DrawingStrategy {

    /**
     * Creatore specifico per le forme di tipo testo.
     */
    private final TextCreator creator;

    /**
     * Coordinate iniziali del click del mouse.
     */
    private double startX;
    private double startY;

    /**
     * Indica se il mouse è attualmente premuto.
     */
    private boolean isPressed = false;

    /**
     * Testo visualizzato come anteprima durante l'interazione.
     */
    private Text previewText;

    /**
     * Costruisce una nuova TextStrategy associandola a un TextCreator.
     * Il TextCreator fornito deve essere quello che mantiene lo stato del testo
     * e della dimensione del font.
     *
     * @param creator l'istanza di TextCreator utilizzata per creare TextShape
     */
    public TextStrategy(TextCreator creator) {
        this.creator = creator;
    }

    /**
     * Gestisce l'evento di pressione del mouse, inizializzando l'anteprima del testo.
     *
     * @param x coordinata X del mouse
     * @param y coordinata Y del mouse
     */
    @Override
    public void onMousePressed(double x, double y) {
        this.startX = x;
        this.startY = y;
        isPressed = true;

        previewText = new Text(x, y, creator.getContent());
        previewText.setFont(Font.font("SansSerif", creator.getFontSize()));
        previewText.setFill(Color.GRAY);
        previewText.setOpacity(0.6); // L'anteprima è semi-trasparente
    }

    /**
     * Aggiorna la posizione e il contenuto dell'anteprima del testo mentre il mouse viene trascinato.
     *
     * @param x coordinata X corrente del mouse
     * @param y coordinata Y corrente del mouse
     */
    @Override
    public void onMouseDragged(double x, double y) {
        if (isPressed && previewText != null) {
            previewText.setX(x);
            previewText.setY(y);

            previewText.setText(creator.getContent());
            previewText.setFont(Font.font("SansSerif", creator.getFontSize()));
        }
    }

    /**
     * Finalizza la creazione della forma testo al rilascio del mouse.
     *
     * @param x           coordinata X del rilascio
     * @param y           coordinata Y del rilascio
     * @param strokeColor colore del bordo
     * @param fillColor   colore di riempimento (non usato per il testo normalmente)
     * @return un Optional contenente la forma creata se valida, altrimenti vuoto
     */
    @Override
    public Optional<ShapeInterface> onMouseReleased(double x, double y, Color strokeColor, Color fillColor) {
        if (!isPressed) {
            return Optional.empty(); // Nessun click valido registrato
        }
        isPressed = false;

        ShapeInterface shape = creator.createShape(startX, startY, x, y, strokeColor, fillColor);
        return Optional.of(shape);
    }

    /**
     * Restituisce l'oggetto {@code Text} attualmente usato come anteprima,
     * da visualizzare nell'interfaccia utente.
     *
     * @return il nodo di anteprima
     */
    @Override
    public Node getPreviewShape() {
        return previewText;
    }
}
