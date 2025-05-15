package group12ahsoftwarearchitecturedesign;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.MenuItem;
import javafx.scene.control.MenuButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Ellipse;

public class FXMLDocumentController implements Initializable {
    @FXML
    private AnchorPane anchorPane;

    @FXML
    private ColorPicker colorPickerFill;

    @FXML
    private ColorPicker colorPickerOutline;

    @FXML
    private MenuItem rectangleButton;

    @FXML
    private MenuItem ellipseButton;

    @FXML
    private MenuItem lineButton;

    @FXML
    private MenuButton menuShapes;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Collegamento eventi ai MenuItem
        rectangleButton.setOnAction(this::createNewRectangle);
        ellipseButton.setOnAction(this::createNewEllipse);
        lineButton.setOnAction(this::createNewLine);
    }

    public void createNewRectangle(ActionEvent event) {
        Rectangle rect = new Rectangle(100, 60);
        rect.setStroke(colorPickerOutline.getValue());
        rect.setFill(colorPickerFill.getValue());
        rect.setX(50);
        rect.setY(50);
        anchorPane.getChildren().add(rect);
    }

    public void createNewEllipse(ActionEvent event) {
        Ellipse ellipse = new Ellipse(75, 50);
        ellipse.setCenterX(100);
        ellipse.setCenterY(100);
        ellipse.setStroke(colorPickerOutline.getValue());
        ellipse.setFill(colorPickerFill.getValue());
        anchorPane.getChildren().add(ellipse);
    }

    public void createNewLine(ActionEvent event) {
        Line line = new Line(50, 50, 150, 150);
        line.setStroke(colorPickerOutline.getValue());
        anchorPane.getChildren().add(line);
    }

    public void newFile(javafx.event.ActionEvent event) {
        System.out.println("Nuovo file creato.");
    }

    @FXML
    public void drawingSelected(javafx.scene.input.MouseEvent event) {
        System.out.println("Disegno selezionato.");
    }

}
