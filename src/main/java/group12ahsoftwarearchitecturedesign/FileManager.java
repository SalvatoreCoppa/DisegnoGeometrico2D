package group12ahsoftwarearchitecturedesign;
import group12ahsoftwarearchitecturedesign.Shape.SerializableShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FileManager {

    public void saveToFile(List<ShapeInterface> shapes, File file) {
        List<Map<String, Object>> serializedShapes = new ArrayList<>();

        for (ShapeInterface shape : shapes) {
            if (shape instanceof SerializableShape serializable) {
                serializedShapes.add(serializable.toSerializableMap());
            }
        }

        String json = toJson(serializedShapes);

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(json);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private String toJson(List<Map<String, Object>> shapes) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < shapes.size(); i++) {
            Map<String, Object> shape = shapes.get(i);
            sb.append("  {\n");
            int j = 0;
            for (Map.Entry<String, Object> entry : shape.entrySet()) {
                sb.append("    \"").append(entry.getKey()).append("\": ");
                Object value = entry.getValue();
                if (value instanceof Number) {
                    sb.append(value);
                } else {
                    sb.append("\"").append(value.toString()).append("\"");
                }
                if (++j < shape.size()) {
                    sb.append(",");
                }
                sb.append("\n");
            }
            sb.append("  }");
            if (i < shapes.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]");
        return sb.toString();
    }
}
