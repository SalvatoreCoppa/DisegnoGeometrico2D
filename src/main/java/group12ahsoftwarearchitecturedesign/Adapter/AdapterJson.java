package group12ahsoftwarearchitecturedesign.Adapter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import group12ahsoftwarearchitecturedesign.Creator.*;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Questa classe agisce come un Adapter per la libreria Gson, implementando l'interfaccia
 * {@code TargetInterface} per fornire funzionalità di serializzazione e deserializzazione
 * di oggetti {@code ShapeInterface} da e verso il formato JSON.
 * <p>
 * Agisce da ponte tra il modello di dati interno (liste di {@code ShapeInterface}) e
 * la rappresentazione esterna (file JSON), utilizzando la libreria Gson come "Adaptee".
 */
public class AdapterJson implements TargetInterface {
    /**
     * L'istanza di Gson, che funge da "Adaptee" in questo pattern Adapter,
     * responsabile della conversione effettiva degli oggetti Java in JSON e viceversa.
     */
    private com.google.gson.Gson gson;

    /**
     * Serializza una lista di mappe che rappresentano le proprietà delle forme in una stringa JSON.
     * Questo metodo inizializza Gson con l'opzione di stampa pretty-printing per una migliore leggibilità.
     * Delega il processo di serializzazione all'oggetto Gson (l'Adaptee).
     *
     * @param data Una lista di {@code Map<String, Object>} dove ogni mappa rappresenta
     *             una forma con le sue proprietà chiave-valore.
     * @return Una stringa JSON formattata che rappresenta i dati forniti.
     */
    @Override
    public String Serialize(List<Map<String, Object>> data) {
        this.gson = new com.google.gson.GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(data);
    }

    /**
     * Deserializza i dati da un file JSON e li converte in una lista di oggetti {@code ShapeInterface}.
     * Il metodo legge il file JSON, lo trasforma in una lista di mappe e poi, per ogni mappa,
     * identifica il tipo di forma e ricrea l'oggetto {@code ShapeInterface} corrispondente
     * utilizzando i rispettivi Creator (es. {@code RectCreator}, {@code EllipseCreator}, {@code LineCreator}).
     *
     * @param file Il file JSON da cui leggere i dati delle forme.
     * @return Una {@code List<ShapeInterface>} contenente le forme ricostruite dal file JSON.
     */
    @Override
    public List<ShapeInterface> Deserialize(File file) {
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
                    case "Polygon" -> {
                        PolygonCreator polygonCreator = new PolygonCreator();

                        // Recupera la lista dei punti
                        List<Double> pointList = (List<Double>) shapeMap.get("points");

                        // Cast a lista di Double
                        List<Double> points = new ArrayList<>();
                        for (Object o : pointList) {
                            points.add(((Number) o).doubleValue());
                        }

                        Color stroke = Color.valueOf((String) shapeMap.get("strokeColor"));
                        Color fill = Color.valueOf((String) shapeMap.get("fillColor"));

                        shapes.add(polygonCreator.createPolygonShape(points, stroke, fill));
                    }
                    case "Text" -> {
                        TextCreator textCreator = new TextCreator();

                        double x = ((Number) shapeMap.get("x")).doubleValue();
                        double y = ((Number) shapeMap.get("y")).doubleValue();
                        String content = (String) shapeMap.get("content");
                        int fontSize = ((Number) shapeMap.get("fontSize")).intValue();
                        String strokeColorStr = (String) shapeMap.get("strokeColor");

                        Color stroke = strokeColorStr.equals("none") ? null : Color.valueOf(strokeColorStr);
                        textCreator.setContent(content);
                        textCreator.setFontSize(fontSize);
                        shapes.add(textCreator.createShape(x, y, 0, 0, stroke, null));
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