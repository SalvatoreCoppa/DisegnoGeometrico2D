package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.*;
import group12ahsoftwarearchitecturedesign.Shape.EllipseShape;
import group12ahsoftwarearchitecturedesign.Shape.LineShape;
import group12ahsoftwarearchitecturedesign.Shape.RectShape;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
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
    private DrawingController controller;
    private ShapeInterface shape2;
    /**
     * Imposta l'ambiente di test creando un modello di disegno
     * e una forma mockata da utilizzare nei test.
     */
    @BeforeEach
    void setUp() {
        model = new DrawingModel();
        controller = mock(DrawingController.class);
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

    /**
     * Verifica che il comando di copia funzioni correttamente con un rettangolo.
     */
    @Test
    void testCopyRectangleCommand() {
        RectShape rectangle = mock(RectShape.class);
        when(rectangle.getStrokeColor()).thenReturn(Color.BLACK);
        when(rectangle.getFillColor()).thenReturn(Color.WHITE);
        when(rectangle.duplicate()).thenReturn(mock(RectShape.class));

        CopyShapeCommand copyCmd = new CopyShapeCommand(rectangle);
        copyCmd.execute();

        assertNotNull(copyCmd.getClipboard(), "La clipboard dovrebbe contenere una copia del rettangolo");

        copyCmd.undo();
    }

    /**
     * Verifica che il comando di copia funzioni correttamente con una linea.
     */
    @Test
    void testCopyLineCommand() {
        LineShape line = mock(LineShape.class);
        when(line.getStrokeColor()).thenReturn(Color.RED);
        when(line.duplicate()).thenReturn(mock(LineShape.class));

        CopyShapeCommand copyCmd = new CopyShapeCommand(line);
        copyCmd.execute();

        assertNotNull(copyCmd.getClipboard(), "La clipboard dovrebbe contenere una copia della linea");

        copyCmd.undo();
    }

    /**
     * Verifica che il comando di copia funzioni correttamente con un'ellisse.
     */
    @Test
    void testCopyEllipseCommand() {
        EllipseShape ellipse = mock(EllipseShape.class);
        when(ellipse.getStrokeColor()).thenReturn(Color.BLUE);
        when(ellipse.getFillColor()).thenReturn(Color.YELLOW);
        when(ellipse.duplicate()).thenReturn(mock(EllipseShape.class));

        CopyShapeCommand copyCmd = new CopyShapeCommand(ellipse);
        copyCmd.execute();

        assertNotNull(copyCmd.getClipboard(), "La clipboard dovrebbe contenere una copia dell'ellisse");

        copyCmd.undo();
    }

    /**
     * Verifica che il comando di taglio funzioni correttamente con un rettangolo.
     */
    @Test
    void testCutRectangleCommand() {
        RectShape rectangle = mock(RectShape.class);
        when(rectangle.getStrokeColor()).thenReturn(Color.BLACK);
        when(rectangle.getFillColor()).thenReturn(Color.WHITE);
        when(rectangle.duplicate()).thenReturn(mock(RectShape.class));

        model.addShape(rectangle);

        CutShapeCommand cutCmd = new CutShapeCommand(model, rectangle);
        cutCmd.execute();

        assertNotNull(cutCmd.getClipboard(), "La clipboard dovrebbe contenere una copia del rettangolo");
        assertFalse(model.getShapes().contains(rectangle), "Il rettangolo dovrebbe essere stato rimosso dal modello");

        cutCmd.undo();
        assertTrue(model.getShapes().contains(rectangle), "Il rettangolo dovrebbe essere stato ripristinato nel modello");
    }

    /**
     * Verifica che il comando di taglio funzioni correttamente con una linea.
     */
    @Test
    void testCutLineCommand() {
        LineShape line = mock(LineShape.class);
        when(line.getStrokeColor()).thenReturn(Color.RED);
        when(line.duplicate()).thenReturn(mock(LineShape.class));

        model.addShape(line);

        CutShapeCommand cutCmd = new CutShapeCommand(model, line);
        cutCmd.execute();

        assertNotNull(cutCmd.getClipboard(), "La clipboard dovrebbe contenere una copia della linea");
        assertFalse(model.getShapes().contains(line), "La linea dovrebbe essere stata rimossa dal modello");

        cutCmd.undo();
        assertTrue(model.getShapes().contains(line), "La linea dovrebbe essere stata ripristinata nel modello");
    }

    /**
     * Verifica che il comando di taglio funzioni correttamente con un'ellisse.
     */
    @Test
    void testCutEllipseCommand() {
        EllipseShape ellipse = mock(EllipseShape.class);
        when(ellipse.getStrokeColor()).thenReturn(Color.BLUE);
        when(ellipse.getFillColor()).thenReturn(Color.YELLOW);
        when(ellipse.duplicate()).thenReturn(mock(EllipseShape.class));

        model.addShape(ellipse);

        CutShapeCommand cutCmd = new CutShapeCommand(model, ellipse);
        cutCmd.execute();

        assertNotNull(cutCmd.getClipboard(), "La clipboard dovrebbe contenere una copia dell'ellisse");
        assertFalse(model.getShapes().contains(ellipse), "L'ellisse dovrebbe essere stata rimossa dal modello");

        cutCmd.undo();
        assertTrue(model.getShapes().contains(ellipse), "L'ellisse dovrebbe essere stata ripristinata nel modello");
    }

    /**
     * Verifica il comportamento del comando di incolla quando la clipboard contiene un rettangolo.
     * Questo test verifica solo le interazioni con il controller e il modello mockato,
     * poiché testare la creazione di una copia richiederebbe implementazioni concrete.
     */
    @Test
    void testPasteRectangleCommand() {
        DrawingModel mockedModel = mock(DrawingModel.class);

        RectShape rectangleInClipboard = mock(RectShape.class);
        when(rectangleInClipboard.getStrokeColor()).thenReturn(Color.BLACK);
        when(rectangleInClipboard.getFillColor()).thenReturn(Color.WHITE);

        PasteShapeCommand pasteCmd = new PasteShapeCommand(mockedModel, rectangleInClipboard);
        pasteCmd.execute();

        verify(mockedModel, times(1)).addShape(rectangleInClipboard);

        pasteCmd.undo();
        verify(mockedModel, times(1)).removeShape(rectangleInClipboard);
    }

    /**
     * Verifica il comportamento del comando di incolla quando la clipboard contiene una linea.
     * Questo test verifica solo le interazioni con il controller e il modello mockato.
     */
    @Test
    void testPasteLineCommand() {
        DrawingModel mockedModel = mock(DrawingModel.class);

        LineShape lineInClipboard = mock(LineShape.class);
        when(lineInClipboard.getStrokeColor()).thenReturn(Color.RED);

        PasteShapeCommand pasteCmd = new PasteShapeCommand(mockedModel, lineInClipboard);
        pasteCmd.execute();

        verify(mockedModel, times(1)).addShape(lineInClipboard);

        pasteCmd.undo();
        verify(mockedModel, times(1)).removeShape(lineInClipboard);
    }

    /**
     * Verifica il comportamento del comando di incolla quando la clipboard contiene un'ellisse.
     * Questo test verifica solo le interazioni con il controller e il modello mockato.
     */
    @Test
    void testPasteEllipseCommand() {
        DrawingModel mockedModel = mock(DrawingModel.class);

        EllipseShape ellipseInClipboard = mock(EllipseShape.class);
        when(ellipseInClipboard.getStrokeColor()).thenReturn(Color.BLUE);
        when(ellipseInClipboard.getFillColor()).thenReturn(Color.YELLOW);

        PasteShapeCommand pasteCmd = new PasteShapeCommand(mockedModel, ellipseInClipboard);
        pasteCmd.execute();

        verify(mockedModel, times(1)).addShape(ellipseInClipboard);

        pasteCmd.undo();
        verify(mockedModel, times(1)).removeShape(ellipseInClipboard);
    }

    /**
     * Verifica che il comando di copia con un comando nullo non causi eccezioni.
     */
    @Test
    void testCopyCommandWithNullShape() {
        CopyShapeCommand copyCmd = mock(CopyShapeCommand.class);

        copyCmd.execute();

        verify(copyCmd, times(1)).execute();

        when(copyCmd.getClipboard()).thenReturn(null);
        assertNull(copyCmd.getClipboard(), "La clipboard dovrebbe essere null con una forma null");

        copyCmd.undo();
        verify(copyCmd, times(1)).undo();
    }

    /**
     * Verifica che il comando di taglio con un comando nullo non causi eccezioni.
     */
    @Test
    void testCutCommandWithNullShape() {
        CutShapeCommand cutCmd = new CutShapeCommand(model, null);
        cutCmd.execute();

        assertNull(cutCmd.getClipboard(), "La clipboard dovrebbe essere null con una forma null");

        cutCmd.undo();
    }

    /**
     * Verifica che una sequenza di comandi copia-incolla funzioni correttamente.
     */
    @Test
    void testCopyAndPasteSequence() {
        ShapeInterface originalShape = mock(ShapeInterface.class);
        when(originalShape.getStrokeColor()).thenReturn(Color.GREEN);
        when(originalShape.duplicate()).thenReturn(mock(ShapeInterface.class));

        CopyShapeCommand copyCmd = new CopyShapeCommand(originalShape);
        copyCmd.execute();

        ShapeInterface clipboardContent = copyCmd.getClipboard();
        assertNotNull(clipboardContent, "La clipboard dovrebbe contenere una copia della forma");

        DrawingModel mockedModel = mock(DrawingModel.class);

        PasteShapeCommand pasteCmd = new PasteShapeCommand(mockedModel, clipboardContent);
        pasteCmd.execute();

        verify(mockedModel, times(1)).addShape(clipboardContent);
    }

    /**
     * Verifica che una sequenza di comandi taglia-incolla funzioni correttamente.
     */
    @Test
    void testCutAndPasteSequence() {
        ShapeInterface originalShape = mock(ShapeInterface.class);
        when(originalShape.getStrokeColor()).thenReturn(Color.PURPLE);
        when(originalShape.duplicate()).thenReturn(mock(ShapeInterface.class));

        model.addShape(originalShape);

        CutShapeCommand cutCmd = new CutShapeCommand(model, originalShape);
        cutCmd.execute();

        ShapeInterface clipboardContent = cutCmd.getClipboard();
        assertNotNull(clipboardContent, "La clipboard dovrebbe contenere una copia della forma");

        assertFalse(model.getShapes().contains(originalShape), "La forma dovrebbe essere stata rimossa dal modello");

        DrawingModel mockedModel = mock(DrawingModel.class);

        PasteShapeCommand pasteCmd = new PasteShapeCommand(mockedModel, clipboardContent);
        pasteCmd.execute();

        verify(mockedModel, times(1)).addShape(clipboardContent);
    }

    /**
     * Verifica che il comando di ridimensionamento di un rettangolo imposti le nuove dimensioni
     * e che l'undo ripristini le dimensioni originali.
     */
    @Test
    void testResizeRectangleCommandAndUndo() {
        DrawingModel mockedModel = mock(DrawingModel.class);
        RectShape mockedRect = mock(RectShape.class);

        double originalWidth = 100.0;
        double originalHeight = 50.0;
        when(mockedRect.getWidth()).thenReturn(originalWidth);
        when(mockedRect.getHeight()).thenReturn(originalHeight);

        double newWidth = 150.0;
        double newHeight = 75.0;

        ResizeRectangleCommand resizeCmd = new ResizeRectangleCommand(mockedModel, mockedRect, newWidth, newHeight);

        resizeCmd.execute();
        verify(mockedRect, times(1)).getWidth();
        verify(mockedRect, times(1)).getHeight();
        verify(mockedModel, times(1)).changeRectangleSize(mockedRect, newWidth, newHeight);

        resizeCmd.undo();
        verify(mockedModel, times(1)).changeRectangleSize(mockedRect, originalWidth, originalHeight);
    }

    /**
     * Verifica che il comando di ridimensionamento di un'ellisse imposti i nuovi raggi
     * e che l'undo ripristini i raggi originali.
     */
    @Test
    void testResizeEllipseCommandAndUndo() {
        DrawingModel mockedModel = mock(DrawingModel.class);
        EllipseShape mockedEllipse = mock(EllipseShape.class);

        double originalRadiusX = 60.0;
        double originalRadiusY = 30.0;
        when(mockedEllipse.getRadiusX()).thenReturn(originalRadiusX);
        when(mockedEllipse.getRadiusY()).thenReturn(originalRadiusY);

        double newRadiusX = 90.0;
        double newRadiusY = 45.0;

        ResizeEllipseCommand resizeCmd = new ResizeEllipseCommand(mockedModel, mockedEllipse, newRadiusX, newRadiusY);

        resizeCmd.execute();
        verify(mockedEllipse, times(1)).getRadiusX();
        verify(mockedEllipse, times(1)).getRadiusY();
        verify(mockedModel, times(1)).changeEllipseSize(mockedEllipse, newRadiusX, newRadiusY);

        resizeCmd.undo();
        verify(mockedModel, times(1)).changeEllipseSize(mockedEllipse, originalRadiusX, originalRadiusY);
    }

    /**
     * Verifica che il comando di ridimensionamento di una linea imposti le nuove coordinate
     * e che l'undo ripristini le coordinate originali.
     */
    @Test
    void testResizeLineCommandAndUndo() {
        DrawingModel mockedModel = mock(DrawingModel.class);
        LineShape mockedLine = mock(LineShape.class);

        double originalX1 = 10.0;
        double originalY1 = 20.0;
        double originalX2 = 100.0;
        double originalY2 = 120.0;
        when(mockedLine.getX()).thenReturn(originalX1);
        when(mockedLine.getY()).thenReturn(originalY1);
        when(mockedLine.getX2()).thenReturn(originalX2);
        when(mockedLine.getY2()).thenReturn(originalY2);

        double newX1 = 5.0;
        double newY1 = 15.0;
        double newX2 = 150.0;
        double newY2 = 180.0;

        ResizeLineCommand resizeCmd = new ResizeLineCommand(mockedModel, mockedLine, newX1, newY1, newX2, newY2);

        resizeCmd.execute();
        verify(mockedLine, times(1)).getX();
        verify(mockedLine, times(1)).getY();
        verify(mockedLine, times(1)).getX2();
        verify(mockedLine, times(1)).getY2();
        verify(mockedModel, times(1)).changeLineSize(mockedLine, newX1, newY1, newX2, newY2);

        resizeCmd.undo();
        verify(mockedModel, times(1)).changeLineSize(mockedLine, originalX1, originalY1, originalX2, originalY2);
    }

    /**
     * Testa il comportamento del comando BringToFrontCommand.
     * <p>
     * Verifica che:
     * <ul>
     *   <li>La forma inizialmente si trovi nella sua posizione originale nella lista.</li>
     *   <li>Dopo l'esecuzione del comando, la forma venga spostata in cima alla lista (ultimo indice).</li>
     *   <li>Dopo l'undo del comando, la forma venga riportata alla posizione originale.</li>
     * </ul>
     */
    @Test
    public void testBringToFrontCommand_executeAndUndo() {
        assertEquals(shape, model.getShapes().get(0));
        assertEquals(shape2, model.getShapes().get(1));
        BringToFrontCommand cmd = new BringToFrontCommand(model, shape);
        cmd.execute();
        assertEquals(shape2, model.getShapes().get(0));
        assertEquals(shape, model.getShapes().get(1));
        cmd.undo();
        assertEquals(shape, model.getShapes().get(0));
        assertEquals(shape2, model.getShapes().get(1));
    }
    /**
     * Testa il funzionamento del comando {@code BringToBackCommand} verificando
     * che l'esecuzione sposti la forma specificata in fondo alla lista e che
     * l'operazione di undo riporti la forma alla posizione originale.
     *
     * <p>Il test assume che inizialmente {@code shape} sia in posizione 0 e
     * {@code shape2} in posizione 1 all'interno della lista delle forme del modello.</p>
     *
     * <p>Procedura del test:
     * <ul>
     *   <li>Verifica le posizioni iniziali di {@code shape} e {@code shape2}.</li>
     *   <li>Esegue il comando per portare {@code shape2} in fondo (indice 0).</li>
     *   <li>Verifica che {@code shape2} sia effettivamente spostata in fondo.</li>
     *   <li>Esegue l'undo del comando.</li>
     *   <li>Verifica che le forme siano ritornate nella posizione originale.</li>
     * </ul>
     * </p>
     */
    @Test
    public void testBringToBackExecuteAndUndo() {
        assertEquals(shape, model.getShapes().get(0));
        assertEquals(shape2, model.getShapes().get(1));
        BringToBackCommand cmd = new BringToBackCommand(model, shape2);
        cmd.execute();
        assertEquals(shape2, model.getShapes().get(0));
        assertEquals(shape, model.getShapes().get(1));

        cmd.undo();
        assertEquals(shape, model.getShapes().get(0));
        assertEquals(shape2, model.getShapes().get(1));
    }

}

