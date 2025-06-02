package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.HashMap;
import java.util.Map;

/**
 * Rappresenta una forma testuale visualizzabile in JavaFX.
 * <p>
 * Estende {@link AbstractShape} e implementa {@link SerializableShape}.
 * Permette di visualizzare del testo in una posizione specifica, con dimensione del font,
 * colore e trasformazioni come rotazione e scala.
 * </p>
 */
public class TextShape extends AbstractShape implements SerializableShape {

    /**
     * Nodo JavaFX per la visualizzazione del testo
     */
    private final Text textNode;

    /**
     * Dimensione del font
     */
    private int fontSize;

    /**
     * Contenuto testuale visualizzato
     */
    private String content;

    /**
     * Crea una nuova forma testuale.
     *
     * @param content     contenuto testuale
     * @param x           coordinata X
     * @param y           coordinata Y
     * @param fontSize    dimensione del font
     * @param strokeColor colore del testo
     */
    public TextShape(String content, double x, double y, int fontSize, Color strokeColor) {
        super(x, y, strokeColor, null);
        this.fontSize = fontSize;
        this.content = content;
        this.textNode = new Text(x, y, content);
        this.textNode.setFill(strokeColor);
        this.textNode.setFont(new Font("SansSerif", fontSize));
    }

    /**
     * Restituisce il nodo JavaFX della forma.
     *
     * @return nodo {@link Text}
     */
    @Override
    public Node getNode() {
        updateNodePosition();
        return textNode;
    }

    /**
     * Aggiorna la posizione del nodo {@link Text} in base ai valori {@code x} e {@code y}.
     */
    @Override
    protected void updateNodePosition() {
        textNode.setX(getX());
        textNode.setY(getY());
    }

    /**
     * Crea una copia della forma testuale.
     *
     * @return nuova istanza con le stesse proprietà
     */
    @Override
    public AbstractShape duplicate() {
        TextShape copy = new TextShape(content, getX(), getY(), fontSize, getStrokeColor());
        copy.setRotation(this.getRotation());
        copy.setScaleX(this.getScaleX());
        copy.setScaleY(this.getScaleY());
        return copy;
    }

    /**
     * Rappresenta la forma in formato serializzabile (mappa).
     *
     * @return mappa contenente tutte le proprietà serializzabili
     */
    @Override
    public Map<String, Object> toSerializableMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("type", "Text");
        map.put("x", getX());
        map.put("y", getY());
        map.put("content", content);
        map.put("fontSize", fontSize);
        map.put("strokeColor", getStrokeColor() != null ? getStrokeColor().toString() : "none");
        map.put("rotation", getRotation());
        map.put("scaleX", getScaleX());
        map.put("scaleY", getScaleY());
        return map;
    }

    /**
     * Centra la forma alle coordinate specificate.
     *
     * @param centerX nuova coordinata X del centro
     * @param centerY nuova coordinata Y del centro
     */
    @Override
    public void centerAt(double centerX, double centerY) {
        setPosition(centerX, centerY);
    }

    /**
     * Imposta un nuovo contenuto testuale.
     *
     * @param content nuovo testo
     */
    public void setContent(String content) {
        this.content = content;
        textNode.setText(content);
    }

    /**
     * Restituisce la dimensione del font.
     *
     * @return dimensione del font
     */
    public int getFontSize() {
        return fontSize;
    }

    /**
     * Imposta la dimensione del font.
     *
     * @param fontSize nuova dimensione
     */
    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
        textNode.setFont(new Font("SansSerif", fontSize));
    }
}
