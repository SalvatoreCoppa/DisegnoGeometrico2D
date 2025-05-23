package group12ahsoftwarearchitecturedesign;

import group12ahsoftwarearchitecturedesign.Command.*;
import group12ahsoftwarearchitecturedesign.Shape.ShapeInterface;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DrawingCommandTest {

    private DrawingModel model;
    private ShapeInterface shape;

    @BeforeEach
    void setUp() {
        model = new DrawingModel();
        shape = mock(ShapeInterface.class);
        when(shape.getStrokeColor()).thenReturn(Color.BLACK);
        when(shape.getFillColor()).thenReturn(Color.WHITE);
        when(shape.getNode()).thenReturn(null); // needed for internal checks
        model.addShape(shape);
    }

    @Test
    void testDeleteShapeCommandAndUndo() {
        DrawingCommand deleteCmd = new DeleteShapeCommand(model, shape);
        deleteCmd.execute();
        assertFalse(model.getShapes().contains(shape), "La forma dovrebbe essere stata rimossa");

        deleteCmd.undo();
        assertTrue(model.getShapes().contains(shape), "La forma dovrebbe essere stata ripristinata con undo");
    }

    @Test
    void testMoveShapeCommandAndUndo() {
        DrawingModel model = mock(DrawingModel.class);
        ShapeInterface shape = mock(ShapeInterface.class);

        when(shape.getX()).thenReturn(5.0);
        when(shape.getY()).thenReturn(10.0);

        MoveShapeCommand moveCmd = new MoveShapeCommand(model, shape, 10, 15);

        moveCmd.execute();
        verify(shape).getX();
        verify(shape).getY();
        verify(model).moveShape(shape, 10, 15);

        moveCmd.undo();
        verify(model).setShapePosition(shape, 5.0, 10.0);
    }


    @Test
    void testChangeStrokeColorCommandAndUndo() {
        Color newColor = Color.BLUE;
        DrawingCommand strokeCmd = new ChangeStrokeColorCommand(model, shape, newColor);
        strokeCmd.execute();
        verify(shape).setStrokeColor(newColor);

        strokeCmd.undo();
        verify(shape, times(1)).setStrokeColor(Color.BLACK);
    }

    @Test
    void testChangeFillColorCommandAndUndo() {
        Color newColor = Color.RED;
        DrawingCommand fillCmd = new ChangeFillColorCommand(model, shape, newColor);
        fillCmd.execute();
        verify(shape).setFillColor(newColor);

        fillCmd.undo();
        verify(shape).setFillColor(Color.WHITE);
    }
}
