module com.wish.watermarkposition {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;


    opens com.wish.watermarkposition to javafx.fxml;
    exports com.wish.watermarkposition;
}