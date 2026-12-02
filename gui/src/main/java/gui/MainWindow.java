package gui;


import eventbroker.EventBroker;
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
    public MainWindow(Stage primaryStage,Network network) {

            primaryStage.setMaximized(true);
        primaryStage.setOnCloseRequest(event -> {
            try {
                EventBroker.getEventBroker().stop();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
            var root = new BorderPane();
            super(root, 200, 150);
            this.smartmeter = new Smartmeter();
            this.smartmeter.startSmartmeter();
            try {
                LogManager logManager = new LogManager(this.smartmeter);
                DashboardPanel dashboard = new DashboardPanel();
                dashboard.createDashboardPanel();
                new DashboardManager(this.smartmeter);
            /*kan want referentie blijft in de lambda
Inventory.instance (static = wortel)
   └─▶ ObservableSet detectedEntities
          └─▶ lijst met listeners
                 └─▶ jouw lambda
                        └─▶ this (de DashboardManager)  ← hij gebruikt voegWidgetToe en smartmeter
            */
                root.setCenter(dashboard.getContent());
                root.setBottom(logManager.getView());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }


            this.primaryStage = primaryStage;
            this.setFill(Color.LIGHTGRAY);


            this.network = network;
            }
        }



