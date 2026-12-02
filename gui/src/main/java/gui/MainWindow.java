package gui;


import gui.dashboard.DashboardPanel;
import gui.grabber.Smartmeter;
import gui.logger.LogManager;
import javafx.geometry.Pos;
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
        var root = new BorderPane();
        super(root,200,150);
        this.smartmeter = new Smartmeter();
        this.smartmeter.startSmartmeter();
        try{
        LogManager logManager = new LogManager(this.smartmeter);
            DashboardPanel dashboard = new DashboardPanel();
            dashboard.createDashboardPanel();

            root.setCenter(dashboard.getContent());
            root.setBottom(logManager.getView());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        this.primaryStage=primaryStage;
        this.setFill(Color.LIGHTGRAY);


        this.network=network;

            }
        }



