module group12ahsoftwarearchitecturedesign {
    requires javafx.controls;
    requires javafx.fxml;

    requires com.dlsc.formsfx;

    opens group12ahsoftwarearchitecturedesign to javafx.fxml;
    exports group12ahsoftwarearchitecturedesign;
}