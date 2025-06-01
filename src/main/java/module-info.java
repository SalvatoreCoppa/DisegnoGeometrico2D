module group12ahsoftwarearchitecturedesign {
    requires javafx.controls;
    requires javafx.fxml;

    requires com.dlsc.formsfx;
    requires com.google.gson;
    requires java.desktop;

    opens group12ahsoftwarearchitecturedesign to javafx.fxml;
    exports group12ahsoftwarearchitecturedesign;

    exports group12ahsoftwarearchitecturedesign.Creator;
    opens group12ahsoftwarearchitecturedesign.Creator to javafx.fxml;

    exports group12ahsoftwarearchitecturedesign.Shape;
    opens group12ahsoftwarearchitecturedesign.Shape to javafx.fxml;

    exports group12ahsoftwarearchitecturedesign.Adapter;
    opens group12ahsoftwarearchitecturedesign.Adapter to javafx.fxml;

    exports group12ahsoftwarearchitecturedesign.Command;
}
