package group12ahsoftwarearchitecturedesign.TargetJson;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

import java.io.File;
import java.util.List;
import java.util.Map;
//ciao
public interface TargetJson {
    public String SerializeToJson(List<Map<String, Object>> data);
    public List<ShapeInterface> DeserializeFromJson( File file );
}
