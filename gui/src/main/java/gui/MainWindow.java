package gui;


import eventbroker.EventBroker;
import gui.dashboard.DashboardControllerSimple;
import gui.dashboard.DashboardManager;
import gui.dashboard.DashboardModel;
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
        primaryStage.setOnCloseRequest(event -> {
            try {
                EventBroker.getEventBroker().stop();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        var dashboard = new DashboardPanel();
        var smartmeter = new Smartmeter();
        dashboard.createDashboardPanel(smartmeter);
        new DashboardManager(smartmeter);


        super(dashboard.getContent(), 1000, 750);

        primaryStage.setMaximized(true);
        this.setFill(Color.LIGHTGRAY);
        this.primaryStage = primaryStage;
        this.network = network;
        this.smartmeter=smartmeter;
        this.smartmeter.startSmartmeter();
    }
}



