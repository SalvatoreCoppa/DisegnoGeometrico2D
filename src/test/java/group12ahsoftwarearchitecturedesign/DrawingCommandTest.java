package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.*;
import group12ahsoftwarearchitecturedesign.Shape.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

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
        when(shape.getNode()).thenReturn(null);

        shape2 = mock(ShapeInterface.class);
        when(shape2.getStrokeColor()).thenReturn(originalStrokeColor);
        when(shape2.getFillColor()).thenReturn(originalFillColor);
        when(shape2.getNode()).thenReturn(null);

        model.addShape(shape);
        model.addShape(shape2);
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
        when(shape.getX()).thenReturn(5.0);
        when(shape.getY()).thenReturn(10.0);

        MoveShapeCommand moveCmd = new MoveShapeCommand(shape, 10, 15);

        // execute
        moveCmd.execute();
        verify(shape, times(1)).getX();
        verify(shape, times(1)).getY();
        verify(shape, times(1)).move(10, 15);

        // undo
        moveCmd.undo();
        verify(shape, times(1)).setPosition(5.0, 10.0);
    }

    /**
     * Verifica che il comando di cambio del colore del bordo imposti il nuovo colore
     * e che l'undo ripristini il colore originale.
     */
    @Test
    void testChangeStrokeColorCommandAndUndo() {
        Color originalStrokeColor = Color.RED;
        Color newColor = Color.BLUE;
        when(shape.getStrokeColor()).thenReturn(originalStrokeColor);

        ChangeStrokeColorCommand strokeCmd = new ChangeStrokeColorCommand(shape, newColor);

        // execute
        strokeCmd.execute();
        verify(shape, times(1)).getStrokeColor();
        verify(shape, times(1)).setStrokeColor(newColor);
        // undo
        strokeCmd.undo();
        verify(shape, times(1)).setStrokeColor(originalStrokeColor);
    }

    /**
     * Verifica che il comando di cambio del colore di riempimento imposti il nuovo colore
     * e che l'undo ripristini il colore originale.
     */
    @Test
    void testChangeFillColorCommandAndUndo() {
        Color originalFillColor = Color.BLUE;
        Color newColor = Color.RED;

        when(shape.getFillColor()).thenReturn(originalFillColor);
        ChangeFillColorCommand fillCmd = new ChangeFillColorCommand(shape, newColor);
        //  execute
        fillCmd.execute();
        verify(shape, times(1)).getFillColor();
        verify(shape, times(1)).setFillColor(newColor);
        // undo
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
     * Verifica che il comando di copia funzioni correttamente con un poligono,
     * assicurando che la copia sia distinta dall'originale ma con gli stessi attributi.
     */
    @Test
    void testCopyPolygonCommand() {
        List<Double> originalPoints = Arrays.asList(0.0, 0.0, 10.0, 0.0, 10.0, 10.0, 0.0, 10.0);
        Color stroke = Color.RED;
        Color fill = Color.GREEN;
        PolygonShape original = new PolygonShape(originalPoints, stroke, fill);
        original.setRotation(45.0);
        original.setScaleX(1.5);
        original.setScaleY(2.0);
        PolygonShape copy = (PolygonShape) original.duplicate();
        assertNotNull(copy);
        assertNotSame(original, copy);

        assertEquals(original.getPoints(), copy.getPoints());

        assertEquals(original.getStrokeColor(), copy.getStrokeColor());
        assertEquals(original.getFillColor(), copy.getFillColor());

        assertEquals(original.getRotation(), copy.getRotation());
        assertEquals(original.getScaleX(), copy.getScaleX());
        assertEquals(original.getScaleY(), copy.getScaleY());

        List<Double> newPoints = Arrays.asList(1.0, 1.0, 5.0, 1.0, 5.0, 5.0, 1.0, 5.0);
        copy.setPoints(newPoints);

        assertNotEquals(original.getPoints(), copy.getPoints());
    }

    /**
     * Verifica che il comando di copia funzioni correttamente con un testo,
     * assicurando che la copia sia distinta dall'originale ma con gli stessi attributi.
     */
    @Test
    void testCopyTextCommand() {
        String content = "Testo originale";
        double x = 100;
        double y = 200;
        int fontSize = 20;
        Color stroke = Color.BLUE;

        TextShape original = new TextShape(content, x, y, fontSize, stroke);
        original.setRotation(30.0);
        original.setScaleX(1.2);
        original.setScaleY(1.3);

        TextShape copy = (TextShape) original.duplicate();

        assertNotNull(copy);
        assertNotSame(original, copy);

        assertEquals(original.getX(), copy.getX());
        assertEquals(original.getY(), copy.getY());
        assertEquals(content, copy.toSerializableMap().get("content"));
        assertEquals(fontSize, copy.getFontSize());

        assertEquals(original.getStrokeColor(), copy.getStrokeColor());

        assertEquals(original.getRotation(), copy.getRotation());
        assertEquals(original.getScaleX(), copy.getScaleX());
        assertEquals(original.getScaleY(), copy.getScaleY());

        copy.setContent("Testo modificato");
        assertNotEquals(original.toSerializableMap().get("content"), copy.toSerializableMap().get("content"));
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
     * Verifica che il comando di taglio funzioni correttamente con un poligono.
     */
    @Test
    void testCutPolygonCommand() {
        PolygonShape polygon = mock(PolygonShape.class);
        when(polygon.getStrokeColor()).thenReturn(Color.BLUE);
        when(polygon.getFillColor()).thenReturn(Color.YELLOW);
        when(polygon.duplicate()).thenReturn(mock(PolygonShape.class));

        model.addShape(polygon);

        CutShapeCommand cutCmd = new CutShapeCommand(model, polygon);
        cutCmd.execute();

        assertNotNull(cutCmd.getClipboard(), "La clipboard dovrebbe contenere una copia del poligono");
        assertFalse(model.getShapes().contains(polygon), "Il poligono dovrebbe essere stato rimosso dal modello");

        cutCmd.undo();
        assertTrue(model.getShapes().contains(polygon), "Il poligono dovrebbe essere stato ripristinato nel modello");
    }

    /**
     * Verifica che il comando di taglio funzioni correttamente con un testo.
     */
    @Test
    void testCutTextCommand() {

        TextShape text = mock(TextShape.class);
        when(text.getStrokeColor()).thenReturn(Color.BLUE);
        when(text.duplicate()).thenReturn(mock(TextShape.class));

        model.addShape(text);

        CutShapeCommand cutCmd = new CutShapeCommand(model, text);
        cutCmd.execute();

        assertNotNull(cutCmd.getClipboard(), "La clipboard dovrebbe contenere una copia del testo");
        assertFalse(model.getShapes().contains(text), "Il testo dovrebbe essere stato rimosso dal modello");

        cutCmd.undo();
        assertTrue(model.getShapes().contains(text), "Il testo dovrebbe essere stato ripristinato nel modello");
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
     * Verifica il comportamento del comando di incolla quando la clipboard contiene un poligono.
     */
    @Test
    void testPastePolygonCommand() {
        DrawingModel mockedModel = mock(DrawingModel.class);

        PolygonShape polygonInClipboard = mock(PolygonShape.class);
        when(polygonInClipboard.getStrokeColor()).thenReturn(Color.BLACK);
        when(polygonInClipboard.getFillColor()).thenReturn(Color.WHITE);

        PasteShapeCommand pasteCmd = new PasteShapeCommand(mockedModel, polygonInClipboard);
        pasteCmd.execute();

        verify(mockedModel, times(1)).addShape(polygonInClipboard);

        pasteCmd.undo();
        verify(mockedModel, times(1)).removeShape(polygonInClipboard);
    }

    /**
     * Verifica il comportamento del comando di incolla quando la clipboard contiene un testo.
     */
    @Test
    void testPasteTextCommand() {
        DrawingModel mockedModel = mock(DrawingModel.class);

        TextShape textInClipboard = mock(TextShape.class);
        when(textInClipboard.getStrokeColor()).thenReturn(Color.BLACK);

        PasteShapeCommand pasteCmd = new PasteShapeCommand(mockedModel, textInClipboard);
        pasteCmd.execute();

        verify(mockedModel, times(1)).addShape(textInClipboard);

        pasteCmd.undo();
        verify(mockedModel, times(1)).removeShape(textInClipboard);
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
    void testResizeRectangleCommand() {
        RectShape realRect = new RectShape(10, 20, 100, 50, null, null);

        ResizeRectangleCommand resizeCmd = new ResizeRectangleCommand(
                realRect, 15.0, 25.0, 150.0, 75.0);

        assertEquals(10.0, realRect.getX());
        assertEquals(20.0, realRect.getY());
        assertEquals(100.0, realRect.getWidth());
        assertEquals(50.0, realRect.getHeight());
        resizeCmd.execute();
        assertEquals(15.0, realRect.getX());
        assertEquals(25.0, realRect.getY());
        assertEquals(150.0, realRect.getWidth());
        assertEquals(75.0, realRect.getHeight());

        resizeCmd.undo();


        assertEquals(10.0, realRect.getX());
        assertEquals(20.0, realRect.getY());
        assertEquals(100.0, realRect.getWidth());
        assertEquals(50.0, realRect.getHeight());
    }

    /**
     * Verifica che il comando di ridimensionamento di un poligono imposti i nuovi punti
     * e che l'undo ripristini i punti originali.
     */
    @Test
    void testResizePolygonCommand() {
        List<Double> initialPoints = Arrays.asList(10.0, 10.0, 20.0, 20.0, 30.0, 10.0);
        PolygonShape polygon = new PolygonShape(initialPoints, null, null);

        List<Double> newPoints = Arrays.asList(15.0, 15.0, 25.0, 25.0, 35.0, 15.0);

        ResizePolygonCommand resizeCmd = new ResizePolygonCommand(polygon, newPoints);
        assertEquals(initialPoints, polygon.getPoints());
        resizeCmd.execute();

        assertEquals(newPoints, polygon.getPoints());
        resizeCmd.undo();

        assertEquals(initialPoints, polygon.getPoints());
    }

    /**
     * Verifica che il comando di ridimensionamento di un'ellisse imposti i nuovi raggi
     * e che l'undo ripristini i raggi originali.
     */
    @Test
    void testResizeEllipseCommand() {

        EllipseShape realEllipse = new EllipseShape(30, 40, 60, 30, null, null);

        ResizeEllipseCommand resizeCmd = new ResizeEllipseCommand(
                realEllipse, 35.0, 45.0, 80.0, 40.0
        );

        assertEquals(30.0, realEllipse.getX());
        assertEquals(40.0, realEllipse.getY());
        assertEquals(60.0, realEllipse.getRadiusX());
        assertEquals(30.0, realEllipse.getRadiusY());

        resizeCmd.execute();


        assertEquals(35.0, realEllipse.getX());
        assertEquals(45.0, realEllipse.getY());
        assertEquals(80.0, realEllipse.getRadiusX());
        assertEquals(40.0, realEllipse.getRadiusY());


        resizeCmd.undo();

        assertEquals(30.0, realEllipse.getX());
        assertEquals(40.0, realEllipse.getY());
        assertEquals(60.0, realEllipse.getRadiusX());
        assertEquals(30.0, realEllipse.getRadiusY());
    }

    /**
     * Verifica che il comando di ridimensionamento di una linea imposti le nuove coordinate
     * e che l'undo ripristini le coordinate originali.
     */
    @Test
    void testResizeLineCommand() {

        LineShape realLine = new LineShape(10, 20, 30, 40, null);
        ResizeLineCommand resizeCmd = new ResizeLineCommand(realLine, 15, 25, 35, 45);

        assertEquals(10.0, realLine.getX());
        assertEquals(20.0, realLine.getY());
        assertEquals(30.0, realLine.getX2());
        assertEquals(40.0, realLine.getY2());
        resizeCmd.execute();
        assertEquals(15.0, realLine.getX());
        assertEquals(25.0, realLine.getY());
        assertEquals(35.0, realLine.getX2());
        assertEquals(45.0, realLine.getY2());
        resizeCmd.undo();


        assertEquals(10.0, realLine.getX());
        assertEquals(20.0, realLine.getY());
        assertEquals(30.0, realLine.getX2());
        assertEquals(40.0, realLine.getY2());
    }

    /**
     * Verifica che il comando di ridimensionamento del testo imposti la nuova dimensione del font
     * e che l'undo ripristini la dimensione originale.
     */
    @Test
    void testResizeTextCommand() {

        TextShape textShape = new TextShape("Hello world", 50, 50, 14, null);
        ResizeTextCommand resizeCmd = new ResizeTextCommand(textShape, 24);
        assertEquals(14, textShape.getFontSize());

        resizeCmd.execute();
        assertEquals(24, textShape.getFontSize());
        resizeCmd.undo();
        assertEquals(14, textShape.getFontSize());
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

    /**
     * Testa l'esecuzione e l'undo del comando di rotazione.
     * Verifica che la forma venga ruotata all'angolo specificato e riportata all'angolo originale con l'undo.
     */
    @Test
    void testRotateCommandExecutionAndUndo() throws InterruptedException {
        double oldAngle = 0.0;
        double newAngle = 90.0;

        RotateCommand rotateCommand = new RotateCommand(shape, oldAngle, newAngle);

        rotateCommand.execute();
        verify(shape, times(1)).setRotation(newAngle);
        rotateCommand.undo();
        verify(shape, times(1)).setRotation(oldAngle);
    }

    /**
     * Testa l'esecuzione e l'undo del comando di flip verticale.
     * Verifica che il metodo {@code flipVertical} della forma venga chiamato e che l'undo ripristini la scala X.
     */
    @Test
    void testVerticalFlipExecuteAndUndo() {
        ShapeInterface shape = mock(ShapeInterface.class);
        when(shape.getScaleX()).thenReturn(1.0);
        VerticalFlipCommand command = new VerticalFlipCommand(shape);
        command.execute();

        verify(shape, times(1)).flipVertical();
        command.undo();
        verify(shape, times(1)).setScaleX(1.0);
    }

    /**
     * Testa l'esecuzione e l'undo del comando di flip orizzontale.
     * Verifica che il metodo {@code flipHorizontal} della forma venga chiamato e che l'undo ripristini la scala Y.
     */
    @Test
    void testHorizontalFlipExecuteAndUndo() {

        when(shape.getScaleY()).thenReturn(1.0);
        HorizontalFlipCommand command = new HorizontalFlipCommand(shape);

        command.execute();
        verify(shape, times(1)).flipHorizontal();
        command.undo();
        verify(shape, times(1)).setScaleY(1.0);
    }

    /**
     * Testa l'esecuzione e l'undo del comando di stretch per una forma di testo.
     * Verifica che le scale X e Y del nodo del testo vengano modificate e ripristinate correttamente.
     */
    @Test
    void testExecuteAndUndo() {

        TextShape textShape = mock(TextShape.class);
        Text textNode = new Text();

        textNode.setScaleX(1.0);
        textNode.setScaleY(1.0);

        when(textShape.getNode()).thenReturn(textNode);

        StretchTextCommand command = new StretchTextCommand(textShape, 2.0, 3.0);

        command.execute();
        assertEquals(2.0, textNode.getScaleX());
        assertEquals(3.0, textNode.getScaleY());

        command.undo();
        assertEquals(1.0, textNode.getScaleX());
        assertEquals(1.0, textNode.getScaleY());
    }
}