package group12ahsoftwarearchitecturedesign.Command;

import group12ahsoftwarearchitecturedesign.FileManager;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.collections.ObservableList;

import java.io.File;
import java.util.List;

/**
 * Implementa il comando per caricare un disegno da un file.
 * Questo comando legge le forme da un file specificato e le aggiunge
 * a una lista osservabile di forme, tipicamente associata al canvas di disegno,
 * sostituendo le forme esistenti.
 */
public class LoadDrawingCommand implements DrawingCommand {

    /**
     * Il file dal quale caricare il disegno.
     */
    private final File file;
    /**
     * La lista osservabile di forme che rappresenta il contenuto corrente del disegno
     * e che verrà aggiornata con le forme caricate dal file.
     */
    private final ObservableList<ShapeInterface> Children;

    /**
     * Costruisce un nuovo comando di caricamento disegno.
     *
     * @param file     Il {@link File} da cui caricare le forme.
     * @param Children La {@link ObservableList} di {@link ShapeInterface} a cui aggiungere le forme caricate.
     */
    public LoadDrawingCommand(File file, ObservableList<ShapeInterface> Children) {
        this.file = file;
        this.Children = Children;
    }

    /**
     * Esegue il comando di caricamento.
     * Utilizza un {@link FileManager} per leggere le forme dal file,
     * svuota la lista corrente di forme nel modello e aggiunge tutte le forme caricate.
     */
    @Override
    public void execute() {
        FileManager fileManager = new FileManager();
        List<ShapeInterface> loadedShapes = fileManager.loadFromFile(file);

        Children.clear();
        Children.addAll(loadedShapes);

    }

    /**
     * Annulla l'esecuzione del comando di caricamento.
     * Questa implementazione del metodo undo è vuota, in quanto un'operazione di caricamento
     * di un file solitamente non è direttamente reversibile in modo semplice,
     * poiché comporterebbe il ripristino dello stato precedente al caricamento.
     */
    @Override
    public void undo() {

    }
}