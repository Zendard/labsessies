module org.example.gui {
    requires javafx.controls;
    requires javafx.fxml;
    requires Framework;
    requires java.desktop;

    opens gui to javafx.fxml;
    opens widgets to javafx.fxml; // FXMLLoader moet @FXML-velden/methoden in widgets bereiken
    exports gui;
    opens gui.dashboard to javafx.fxml;
}