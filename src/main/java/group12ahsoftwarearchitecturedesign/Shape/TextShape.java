package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.HashMap;
import java.util.Map;

/**
 * Rappresenta una forma testuale, disegnata come una stringa di testo con posizione e dimensione.
 */
public class TextShape extends AbstractShape implements SerializableShape {
    private final Text textNode;
    private int fontSize;
    private String content;

    /**
     * Costruttore della TextShape.
     *
     * @param content     testo da visualizzare
     * @param x           coordinata X
     * @param y           coordinata Y (baseline del testo)
     * @param fontSize    dimensione del carattere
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

    @Override
    public Node getNode() {
        updateNodePosition(); // assicura che il nodo sia aggiornato prima di usarlo
        return textNode;
    }

    @Override
    protected void updateNodePosition() {
        textNode.setX(getX());
        textNode.setY(getY());
    }

    @Override
    public AbstractShape duplicate() {
        return new TextShape(content, getX(), getY(), fontSize, getStrokeColor());
    }

    @Override
    public Map<String, Object> toSerializableMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("type", "Text");
        map.put("x", getX());
        map.put("y", getY());
        map.put("content", content);
        map.put("fontSize", fontSize);
        map.put("strokeColor", getStrokeColor() != null ? getStrokeColor().toString() : "none");
        map.put("rotation", getNode().getRotate());
        map.put("scaleX", getNode().getScaleX());
        map.put("scaleY", getNode().getScaleY());

        return map;
    }

    @Override
    public void centerAt(double centerX, double centerY) {
        setPosition(centerX, centerY); // Il testo sarà centrato sulla baseline, adattabile se servono miglioramenti visivi
    }

    // Getter e Setter
    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
        textNode.setText(content);
    }

    public int getFontSize() {
        return fontSize;
    }

    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
        textNode.setFont(new Font("SansSerif", fontSize));
    }
}
