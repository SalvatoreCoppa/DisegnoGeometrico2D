// TextStrategy.java
package group12ahsoftwarearchitecturedesign.Strategy;

import group12ahsoftwarearchitecturedesign.Creator.TextCreator; // Importa specificamente TextCreator
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.text.Font; // Importa Font
import javafx.scene.text.Text; // Importa Text

import java.util.Optional;

/**
 * Strategia per il disegno di testi. Quando l'utente clicca nell'area di disegno,
 * viene inserito un oggetto {@link group12ahsoftwarearchitecturedesign.Shape.TextShape}
 * con il contenuto e dimensione correnti forniti dal {@link TextCreator} associato.
 *
 * <p>Questa strategia gestisce la visualizzazione di un'anteprima del testo durante il click
 * e delega la creazione finale della {@code TextShape} al {@code TextCreator}.</p>
 *
 * <p>Funziona principalmente con un evento di click del mouse, non richiedendo un trascinamento significativo.</p>
 */
public class TextStrategy implements DrawingStrategy {

    private final TextCreator creator; // Riferimento specifico al TextCreator
    private double startX;
    private double startY;
    private boolean isPressed = false;
    private Text previewText; // Il nodo JavaFX usato per l'anteprima del testo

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

    @Override
    public void onMousePressed(double x, double y) {
        this.startX = x;
        this.startY = y;
        isPressed = true;

        // Creiamo l'anteprima del testo qui.
        // Utilizziamo i valori correnti di content e fontSize dal TextCreator,
        // che saranno stati aggiornati dal DrawingController tramite i setter.
        previewText = new Text(x, y, creator.getContent());
        previewText.setFont(Font.font("SansSerif", creator.getFontSize()));
        previewText.setFill(Color.GRAY); // L'anteprima ha un colore temporaneo per distinguersi
        previewText.setOpacity(0.6); // Rendiamo l'anteprima semi-trasparente
    }

    @Override
    public void onMouseDragged(double x, double y) {
        // Per il testo, il drag non è tipicamente usato per "disegnare" ma per "spostare" il punto di inserimento.
        // Aggiorniamo la posizione dell'anteprima.
        if (isPressed && previewText != null) {
            previewText.setX(x);
            previewText.setY(y);

            // Aggiorniamo anche il contenuto e la dimensione dell'anteprima,
            // nel caso in cui l'utente stia digitando o cambiando dimensione
            // mentre tiene premuto il mouse (scenario meno comune ma possibile).
            // Il controller deve chiamare i setter del creator in tempo reale.
            previewText.setText(creator.getContent());
            previewText.setFont(Font.font("SansSerif", creator.getFontSize()));
        }
    }

    @Override
    public Optional<ShapeInterface> onMouseReleased(double x, double y, Color strokeColor, Color fillColor) {
        if (!isPressed) {
            return Optional.empty(); // Nessun click o rilascio non valido
        }
        isPressed = false;

        // Il nodo di anteprima viene rimosso dal controller dopo la creazione della forma finale.
        // Qui, semplicemente resetto il riferimento.
        // previewText = null; // Il controller si occupa di rimuoverlo e di resettarlo se necessario

        // Richiediamo al TextCreator di creare la forma.
        // Il TextCreator userà i suoi valori interni (content, fontSize) che sono stati
        // aggiornati dal DrawingController tramite i setter prima di questa chiamata.
        ShapeInterface shape = creator.createShape(startX, startY, x, y, strokeColor, fillColor);
        return Optional.of(shape);
    }

    @Override
    public Node getPreviewShape() {
        // Restituisce il nodo di anteprima corrente.
        // Il DrawingController lo aggiungerà/rimuoverà dall'AnchorPane.
        return previewText;
    }
}