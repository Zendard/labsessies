module org.example.gui {
    requires javafx.controls;
    requires javafx.fxml;
    requires Framework;
    requires java.desktop;

    opens gui to javafx.fxml;
    opens gui.widgets to javafx.fxml;
    exports gui;
    opens gui.dashboard to javafx.fxml;

    requires org.json;
    opens gui.logger to javafx.fxml;
    exports main;
    opens main to javafx.fxml;
}