package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.*;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

/**
 * Classe di test per verificare il comportamento dei comandi
 * relativi alle operazioni sulle forme (aggiunta, cancellazione,
 * spostamento, cambio colore) nel modello di disegno.
 */
public class DrawingCommandTest {

    private final Color originalStrokeColor = Color.BLACK;
    private final Color originalFillColor = Color.WHITE;
    private DrawingModel model;
    private ShapeInterface shape;

    /**
     * Imposta l'ambiente di test creando un modello di disegno
     * e una forma mockata da utilizzare nei test.
     */
    @BeforeEach
    void setUp() {
        model = new DrawingModel();
        shape = mock(ShapeInterface.class);
        when(shape.getStrokeColor()).thenReturn(originalStrokeColor);
        when(shape.getFillColor()).thenReturn(originalFillColor);
        when(shape.getNode()).thenReturn(null); // necessario per i controlli interni
        model.addShape(shape);
    }

    /**
     * Verifica che il comando di cancellazione rimuova correttamente la forma
     * e che l'operazione di undo la ripristini.
     */
    @Test
    void testDeleteShapeCommandAndUndo() {
        DrawingCommand deleteCmd = new DeleteShapeCommand(model, shape);
        deleteCmd.execute();
        assertFalse(model.getShapes().contains(shape), "La forma dovrebbe essere stata rimossa");

        deleteCmd.undo();
        assertTrue(model.getShapes().contains(shape), "La forma dovrebbe essere stata ripristinata con undo");
    }

    /**
     * Verifica che il comando di spostamento chiami i metodi attesi
     * e che l'operazione di undo riporti la forma alla posizione originale.
     */
    @Test
    void testMoveShapeCommandAndUndo() {
        DrawingModel mockedModel = mock(DrawingModel.class);
        ShapeInterface mockedShape = mock(ShapeInterface.class);

        when(mockedShape.getX()).thenReturn(5.0);
        when(mockedShape.getY()).thenReturn(10.0);

        MoveShapeCommand moveCmd = new MoveShapeCommand(mockedModel, mockedShape, 10, 15);

        moveCmd.execute();
        verify(mockedShape, times(1)).getX();
        verify(mockedShape, times(1)).getY();
        verify(mockedModel, times(1)).moveShape(mockedShape, 10, 15);

        moveCmd.undo();
        verify(mockedModel, times(1)).setShapePosition(mockedShape, 5.0, 10.0);
    }

    /**
     * Verifica che il comando di cambio del colore del bordo imposti il nuovo colore
     * e che l'undo ripristini il colore originale.
     */
    @Test
    void testChangeStrokeColorCommandAndUndo() {
        Color newColor = Color.BLUE;
        DrawingCommand strokeCmd = new ChangeStrokeColorCommand(model, shape, newColor);

        strokeCmd.execute();
        verify(shape, times(1)).setStrokeColor(newColor);

        strokeCmd.undo();
        verify(shape, times(1)).setStrokeColor(originalStrokeColor);
    }

    /**
     * Verifica che il comando di cambio del colore di riempimento imposti il nuovo colore
     * e che l'undo ripristini il colore originale.
     */
    @Test
    void testChangeFillColorCommandAndUndo() {
        Color newColor = Color.RED;
        DrawingCommand fillCmd = new ChangeFillColorCommand(model, shape, newColor);

        fillCmd.execute();
        verify(shape, times(1)).setFillColor(newColor);

        fillCmd.undo();
        verify(shape, times(1)).setFillColor(originalFillColor);
    }
}
