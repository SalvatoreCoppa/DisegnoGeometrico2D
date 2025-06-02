package group12ahsoftwarearchitecturedesign.Shape;

import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.HashMap;
import java.util.Map;

public class TextShape extends AbstractShape implements SerializableShape {

    private final Text textNode;
    private int fontSize;
    private String content;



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
        updateNodePosition();
        return textNode;
    }

    @Override
    protected void updateNodePosition() {
        textNode.setX(getX());
        textNode.setY(getY());
    }

    @Override
    public AbstractShape duplicate() {
        TextShape copy = new TextShape(content, getX(), getY(), fontSize, getStrokeColor());
        copy.setRotation(this.getRotation());
        copy.setScaleX(this.getScaleX());
        copy.setScaleY(this.getScaleY());
        return copy;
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
        map.put("rotation", getRotation());
        map.put("scaleX", getScaleX());
        map.put("scaleY", getScaleY());
        return map;
    }

    @Override
    public void centerAt(double centerX, double centerY) {
        setPosition(centerX, centerY);
    }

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