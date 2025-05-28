package group12ahsoftwarearchitecturedesign.Adapter;

import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Questa interfaccia definisce il "Target" nel pattern Adapter.
 * <p>
 * Rappresenta l'interfaccia che il "Client"
 * si aspetta di utilizzare per le operazioni di serializzazione e deserializzazione delle forme.
 * Le classi che implementano questa interfaccia devono fornire un modo per convertire
 * una lista di dati di forme in un formato serializzabile (es. JSON) e viceversa.
 */
public interface TargetInterface {
    /**
     * Serializza una lista di dati rappresentanti le forme in una stringa.
     * Questa stringa può poi essere salvata su un file o trasmessa.
     *
     * @param data Una lista di mappe, dove ogni mappa rappresenta una forma
     *             con le sue proprietà (es. tipo, coordinate, colori).
     * @return Una stringa contenente i dati serializzati. Il formato esatto dipende
     * dall'implementazione (es. JSON, XML).
     */
    String Serialize(List<Map<String, Object>> data);

    /**
     * Deserializza i dati da un file e li converte in una lista di oggetti {@code ShapeInterface}.
     * Questo metodo è responsabile della lettura del file e della ricostruzione degli oggetti forma
     * basandosi sul loro contenuto.
     *
     * @param file Il file da cui leggere i dati serializzati.
     * @return Una {@code List<ShapeInterface>} contenente gli oggetti forma ricostruiti dal file.
     */
    List<ShapeInterface> Deserialize(File file);
}