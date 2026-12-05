package gui;


import eventbroker.EventBroker;
import gui.dashboard.DashboardManager;
import gui.dashboard.DashboardPanel;
import gui.grabber.Smartmeter;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import network.Network;

public class MainWindow extends Scene {
    final Stage primaryStage;

    public MainWindow(Stage primaryStage, Network network) {
        primaryStage.setOnCloseRequest(event -> {
            try {
                EventBroker.getEventBroker().stop();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        var dashboard = new DashboardPanel();
        var smartmeter = new Smartmeter();
        dashboard.createDashboardPanel(smartmeter, network, primaryStage);
        new DashboardManager(smartmeter);


        super(dashboard.getContent(), 1000, 750);

        primaryStage.setMaximized(true);
        this.setFill(Color.LIGHTGRAY);
        this.primaryStage = primaryStage;
        smartmeter.startSmartmeter();
    }
}



