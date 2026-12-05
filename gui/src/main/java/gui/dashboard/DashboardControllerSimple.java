package gui.dashboard;


import gui.ConnectWindow;
import gui.grabber.Entity;
import gui.grabber.Inventory;
import gui.grabber.Smartmeter;
import gui.logger.LogManager;
import gui.widgets.*;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import network.Network;
import org.json.JSONObject;

import java.io.IOException;

public class DashboardControllerSimple {

    // Singleton patroon
    private final static DashboardControllerSimple controller = new DashboardControllerSimple();
    private DashboardModel dashboardModel;
    private Smartmeter grabber;
    private Network network;
    // Voor grafiek
    private long baseTimestamp = System.currentTimeMillis();
    private Stage primaryStage;

    @FXML
    private LineChart<Integer, Integer> chart;
    @FXML
    private FlowPane widgets;
    @FXML
    private Label statusLabel;
    @FXML
    private AnchorPane logs;

    private DashboardControllerSimple() {
        this.setDashboardModel(DashboardModel.getDashboardModel());
    }

    public static DashboardControllerSimple getController() {
        return controller;
    }

    public void setDashboardModel(DashboardModel model) {
        this.dashboardModel = model;
    }

    public void setNetwork(Network network) {
        this.network = network;
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void setGrabber(Smartmeter grabber) {
        this.grabber = grabber;
    }

    @FXML
    public void initialize() {
        // Geef statusMessage weer via statusLabel
        statusLabel.textProperty().bind(dashboardModel.statusMessageProperty());

        // Voeg widgets toe aan de GUI als het model veranderd
        DashboardModel.getDashboardModel().getWidgets().addListener((ListChangeListener<DevicePanel>) change -> {
            while (change.next()) {
                for (DevicePanel widget : change.getAddedSubList()) {
                    widgets.getChildren().add(widget.getContent());
                    LogManager.log("Added "+widget.id);
                    dashboardModel.setStatusMessage("Added " + widget.id);
                }
            }
        });

        // Maak logManager
        try {
            var logManager = new LogManager(this.grabber);
            logs.getChildren().add(logManager.getView());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Geef namen aan data series van de grafiek
        dashboardModel.getGeneratedPowerSeries().setName("Generated Power");
        dashboardModel.getUsedPowerSeries().setName("Used Power");
        dashboardModel.getNetPowerSeries().setName("Net Power");

        // Voeg de data series toe aan de grafiek
        chart.getData().add(dashboardModel.getGeneratedPowerSeries());
        chart.getData().add(dashboardModel.getUsedPowerSeries());
        chart.getData().add(dashboardModel.getNetPowerSeries());

        // Geef kleuren aan de grafieken
        dashboardModel.getGeneratedPowerSeries().getNode().setStyle("-fx-stroke:#00ff00;");
        dashboardModel.getUsedPowerSeries().getNode().setStyle("-fx-stroke:#ff0000;");
        dashboardModel.getNetPowerSeries().getNode().setStyle("-fx-stroke:#000000;");

        // X-as en Y-as schalen zich volgens de data
        chart.getXAxis().setAutoRanging(true);
        chart.getYAxis().setAutoRanging(true);

        // Update grafiek als we data ontvangen
        grabber.currentEventProperty().addListener((obs, oud, nieuw) -> {
            if (nieuw == null) return;
            // Enkel smartmeter-data event heeft gegevens voor grafiek
            if (!nieuw.getType().equals("smartmeter-data")) return;

            JSONObject json = new JSONObject(nieuw.getMessage());
            Integer usedPower = json.getInt("used-power");
            Integer generatedPower = json.getInt("generated-power");
            // Converteer naar relatieve tijd, anders heel lange x-as
            int timestamp = Math.toIntExact(json.getLong("timestamp") - baseTimestamp);

            // Voeg nieuwe gegevens toe aan de series
            dashboardModel.getGeneratedPowerSeries().getData().add(new XYChart.Data<>(timestamp, generatedPower));
            dashboardModel.getUsedPowerSeries().getData().add(new XYChart.Data<>(timestamp, -usedPower));
            dashboardModel.getNetPowerSeries().getData().add(new XYChart.Data<>(timestamp, generatedPower - usedPower));
        });
    }

    @FXML
    private void removeDevices() {
        // Verwijder uit model
        dashboardModel.getWidgets().clear();
        // Verwijder uit view
        widgets.getChildren().clear();
        // Verwijder uit inventory
        Inventory.getInstance().getDetectedEntities().clear();

        // Smartmeter weer toevoegen
        Inventory.getInstance().getDetectedEntities().add(new Entity("SmartMeter","SM"));

        dashboardModel.setStatusMessage("Removed devices");
        LogManager.log("Removed devices");
    }

    @FXML
    private void resetChart() {
        // Verwijder data uit series
        dashboardModel.getUsedPowerSeries().getData().clear();
        dashboardModel.getGeneratedPowerSeries().getData().clear();
        dashboardModel.getNetPowerSeries().getData().clear();
        // Laat relatieve tijd terug van 0 beginnen
        baseTimestamp = System.currentTimeMillis();

        dashboardModel.setStatusMessage("Reset chart");
        LogManager.log("Reset chart");
    }

    // Maak dialog window om host en port te vragen
    @FXML
    private void handleConnect() {
        final Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.initOwner(primaryStage);
        var dialogScene = new ConnectWindow(dialogStage, network);
        dialogStage.setScene(dialogScene);
        dialogStage.show();
    }
}
