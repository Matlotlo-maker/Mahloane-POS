module com.example.mahloanepos {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.mahloanepos to javafx.fxml;

    exports com.example.mahloanepos;

}
