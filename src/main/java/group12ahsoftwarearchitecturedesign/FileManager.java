package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Shape.SerializableShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import group12ahsoftwarearchitecturedesign.TargetJson.AdapterJson;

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

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(new AdapterJson().SerializeToJson(serializedShapes));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     * Carica da file una lista di forme serializzate in formato JSON.
     * Crea le istanze appropriate in base al tipo specificato nel JSON.
     *
     * @param file File da cui leggere le forme.
     * @return Lista di oggetti ShapeInterface deserializzati.
     */
    public List<ShapeInterface> loadFromFile(File file) {
        List<ShapeInterface> shapes = new ArrayList<>();
        shapes = new AdapterJson().DeserializeFromJson(file);
        return shapes;
    }
}

