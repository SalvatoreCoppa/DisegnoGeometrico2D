/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXML.java to edit this template
 */
package group12ahsoftwarearchitecturedesign;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 *
 * @author Group12 (Gabriele Balestrieri, Simone Borrelli, Salvatore Coppa, Antonio Graziosi)
 */
public class DisegnoGeometrico extends Application {

    /**
     * @param stage
     * @throws Exception
     * Start the application, give it a title and an icon, also the "FXML" file is loaded
     */
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("FXMLDocument.fxml"));

        Scene scene = new Scene(root);

        stage.setTitle("Group 12 - DisegnoGeometrico");
        stage.getIcons().add(new Image(getClass().getResourceAsStream("group12ahsoftwarearchitecturedesign/img/paint-icon.png")));
        stage.setScene(scene);
        stage.show();
    }

    /**
     * @param args the command line arguments
     * It launches the program.
     */
    public static void main(String[] args) {
        launch(args);
    }

}
