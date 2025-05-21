package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Shape.SerializableShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * La classe {@code FileManager} si occupa della serializzazione delle forme grafiche
 * in formato JSON e del salvataggio su file.
 *
 * <p>Le forme devono implementare l'interfaccia {@link SerializableShape}, che fornisce
 * un metodo per convertire la forma in una mappa serializzabile.</p>
 */
public class FileManager {

    /**
     * Salva su file la lista di forme fornite, serializzandole in formato JSON.
     *
     * @param shapes Lista di oggetti che implementano {@link ShapeInterface}; verranno considerati
     *               solo quelli che implementano anche {@link SerializableShape}.
     * @param file   Il file su cui verranno salvate le informazioni serializzate.
     */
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

    /**
     * Converte una lista di mappe (ognuna rappresentante una forma serializzata) in una stringa JSON.
     *
     * @param shapes Lista di mappe con le proprietà serializzate delle forme.
     * @return Una stringa in formato JSON rappresentante tutte le forme.
     */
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
