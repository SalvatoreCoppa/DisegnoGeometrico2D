package group12ahsoftwarearchitecturedesign.Adapter;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

import java.io.File;
import java.util.List;
import java.util.Map;

//ciao
public interface TargetInterface {
    String Serialize(List<Map<String, Object>> data);

    List<ShapeInterface> Deserialize(File file);
}
