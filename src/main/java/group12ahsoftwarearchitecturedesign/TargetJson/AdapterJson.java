package group12ahsoftwarearchitecturedesign.TargetJson;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import group12ahsoftwarearchitecturedesign.Creator.EllipseCreator;
import group12ahsoftwarearchitecturedesign.Creator.LineCreator;
import group12ahsoftwarearchitecturedesign.Creator.RectCreator;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AdapterJson implements TargetJson {
    private com.google.gson.Gson gson; // L'Adaptee


    @Override
    public String SerializeToJson(List<Map<String, Object>> data) {
        this.gson = new com.google.gson.GsonBuilder().setPrettyPrinting().create();
        //delego il lavoro all'Adapte che in tal caso chiama la sua specif request
        return gson.toJson(data);
    }

    @Override
    public List<ShapeInterface> DeserializeFromJson(File file) {
        List<ShapeInterface> shapes = new ArrayList<>();
        try (FileReader reader = new FileReader(file)) {
            List<Map<String, Object>> data = new Gson().fromJson(reader,
                    new TypeToken<List<Map<String, Object>>>() {
                    }.getType());
            for (Map<String, Object> shapeMap : data) {
                String type = (String) shapeMap.get("type");

                switch (type) {
                    case "Rectangle" -> {
                        RectCreator rectCreator = new RectCreator();
                        double x = ((Number) shapeMap.get("X")).doubleValue();
                        double y = ((Number) shapeMap.get("Y")).doubleValue();
                        double width = ((Number) shapeMap.get("width")).doubleValue();
                        double height = ((Number) shapeMap.get("height")).doubleValue();
                        Color stroke = Color.valueOf((String) shapeMap.get("strokeColor"));
                        Color fill = Color.valueOf((String) shapeMap.get("fillColor"));
                        shapes.add(rectCreator.createShape(x, y, width, height, stroke, fill));
                    }
                    case "Ellipse" -> {
                        EllipseCreator ellipseCreator = new EllipseCreator();
                        double centerX = ((Number) shapeMap.get("centerX")).doubleValue();
                        double centerY = ((Number) shapeMap.get("centerY")).doubleValue();
                        double radiusX = ((Number) shapeMap.get("radiusX")).doubleValue();
                        double radiusY = ((Number) shapeMap.get("radiusY")).doubleValue();
                        Color stroke = Color.valueOf((String) shapeMap.get("strokeColor"));
                        Color fill = Color.valueOf((String) shapeMap.get("fillColor"));
                        shapes.add(ellipseCreator.createShape(centerX, centerY, radiusX, radiusY, stroke, fill));
                    }
                    case "Line" -> {
                        LineCreator lineCreator = new LineCreator();
                        double x1 = ((Number) shapeMap.get("X1")).doubleValue();
                        double y1 = ((Number) shapeMap.get("Y1")).doubleValue();
                        double x2 = ((Number) shapeMap.get("X2")).doubleValue();
                        double y2 = ((Number) shapeMap.get("Y2")).doubleValue();
                        Color stroke = Color.valueOf((String) shapeMap.get("strokeColor"));
                        shapes.add(lineCreator.createShape(x1, y1, x2, y2, stroke, null));
                    }
                    default -> System.err.println("Tipo non riconosciuto: " + type);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return shapes;
    }
}

