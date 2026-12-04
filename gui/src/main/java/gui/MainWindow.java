package gui;


import eventbroker.EventBroker;
import gui.dashboard.DashboardControllerSimple;
import gui.dashboard.DashboardManager;
import gui.dashboard.DashboardPanel;
import gui.grabber.Smartmeter;
import gui.logger.LogManager;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import network.Network;

import java.io.IOException;

public class MainWindow extends Scene {
    Stage primaryStage;
    private final Smartmeter smartmeter;
    private final Network network;

    public MainWindow(Stage primaryStage, Network network) {
        primaryStage.setMaximized(true);
        primaryStage.setOnCloseRequest(event -> {
            try {
                EventBroker.getEventBroker().stop();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        var dashboard = new DashboardPanel();
        var smartmeter = new Smartmeter();
        DashboardControllerSimple.getController().setSmartmeter(smartmeter);
        new DashboardManager(smartmeter);

        dashboard.createDashboardPanel();

        super(dashboard.getContent(), 200, 150);

        this.setFill(Color.LIGHTGRAY);
        this.primaryStage = primaryStage;
        this.network = network;
        this.smartmeter=smartmeter;
        this.smartmeter.startSmartmeter();
    }
}



