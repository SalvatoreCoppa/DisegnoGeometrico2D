module com.example.group12ahsoftwarearchitecturedesign {
    requires javafx.controls;
    requires javafx.fxml;

    requires com.dlsc.formsfx;

    opens com.example.group12ahsoftwarearchitecturedesign to javafx.fxml;
    exports com.example.group12ahsoftwarearchitecturedesign;
}