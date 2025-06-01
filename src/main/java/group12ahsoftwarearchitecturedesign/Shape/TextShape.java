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

    private double scaleX = 1.0;
    private double scaleY = 1.0;
    private double rotation = 0.0;

    public TextShape(String content, double x, double y, int fontSize, Color strokeColor) {
        super(x, y, strokeColor, null);
        this.fontSize = fontSize;
        this.content = content;
        this.textNode = new Text(x, y, content);
        this.textNode.setFill(strokeColor);
        this.textNode.setFont(new Font("SansSerif", fontSize));
        applyTransforms();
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

    private void applyTransforms() {
        textNode.setScaleX(scaleX);
        textNode.setScaleY(scaleY);
        textNode.setRotate(rotation);
    }

    // Override rotazione
    @Override
    public void setRotation(double angle) {
        this.rotation = angle;
        applyTransforms();
    }

    @Override
    public double getRotation() {
        return rotation;
    }

    // Override scala
    @Override
    public void setScaleX(double scaleX) {
        this.scaleX = scaleX;
        applyTransforms();
    }

    @Override
    public double getScaleX() {
        return scaleX;
    }

    @Override
    public void setScaleY(double scaleY) {
        this.scaleY = scaleY;
        applyTransforms();
    }

    @Override
    public double getScaleY() {
        return scaleY;
    }

    // Flip coerenti
    @Override
    public void flipHorizontal() {
        setScaleY(getScaleY() * -1);
    }

    @Override
    public void flipVertical() {
        setScaleX(getScaleX() * -1);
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
