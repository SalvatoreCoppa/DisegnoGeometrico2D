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

/**
 * Controller principale per la gestione del disegno di forme su un'area di lavoro.
 * Permette all'utente di selezionare e disegnare rettangoli, ellissi e linee con colori personalizzati.
 */
public class DrawingController implements Initializable {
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

    /**
     * Inizializza il controller collegando gli eventi dei pulsanti del menu alle rispettive funzioni di disegno.
     *
     * @param url            L'URL del file FXML.
     * @param rb Risorse utilizzate per l'internazionalizzazione (non utilizzato in questo caso).
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Collegamento eventi ai MenuItem
        rectangleButton.setOnAction(this::createNewRectangle);
        ellipseButton.setOnAction(this::createNewEllipse);
        lineButton.setOnAction(this::createNewLine);
    }

    /**
     * Restituisce il pannello principale (AnchorPane) dove vengono disegnate le forme.
     *
     * @return AnchorPane contenente le forme disegnate.
     */
    public AnchorPane getAnchorPane() {
        return anchorPane;
    }

    /**
     * Crea e aggiunge una nuova linea all'area di disegno.
     *
     * @param event Evento di click associato alla voce di menu "Linea".
     */
    public void createNewLine(ActionEvent event) {
        Line line = new Line(50, 50, 150, 150);
        line.setStroke(colorPickerOutline.getValue());
        anchorPane.getChildren().add(line);
    }

    /**
     * Crea e aggiunge un nuovo rettangolo all'area di disegno.
     *
     * @param event Evento di click associato alla voce di menu "Rettangolo".
     */
    public void createNewRectangle(ActionEvent event) {
        Rectangle rect = new Rectangle(100, 60);
        rect.setStroke(colorPickerOutline.getValue());
        rect.setFill(colorPickerFill.getValue());
        rect.setX(50);
        rect.setY(50);
        anchorPane.getChildren().add(rect);
    }

    /**
     * Crea e aggiunge una nuova ellisse all'area di disegno.
     *
     * @param event Evento di click associato alla voce di menu "Ellisse".
     */
    public void createNewEllipse(ActionEvent event) {
        Ellipse ellipse = new Ellipse(75, 50);
        ellipse.setCenterX(100);
        ellipse.setCenterY(100);
        ellipse.setStroke(colorPickerOutline.getValue());
        ellipse.setFill(colorPickerFill.getValue());
        anchorPane.getChildren().add(ellipse);
    }

    /**
     * Metodo placeholder per la creazione di un nuovo file.
     *
     * @param event Evento associato alla creazione di un nuovo file.
     */
    public void newFile(javafx.event.ActionEvent event) {
        System.out.println("Nuovo file creato.");
    }

    /**
     * Metodo chiamato quando un disegno viene selezionato tramite un click del mouse.
     *
     * @param event Evento del mouse associato alla selezione di una forma.
     */
    @FXML
    public void drawingSelected(javafx.scene.input.MouseEvent event) {
        System.out.println("Disegno selezionato.");
    }

}
