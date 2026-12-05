package gui.dashboard;


import gui.ConnectWindow;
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

    private final static DashboardControllerSimple controller = new DashboardControllerSimple();
    private DashboardModel dashboardModel;
    private Smartmeter grabber;
    private Network network;
    private int id = 0;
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

    public static DashboardControllerSimple getController() {
        return controller;
    }

    private DashboardControllerSimple() {
        this.setDashboardModel(DashboardModel.getDashboardModel());
    }

    public void setDashboardModel(DashboardModel model) {
        this.dashboardModel = model;
    }

    public void setNetwork(Network network) {
        this.network=network;
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage=primaryStage;
    }

    public void setGrabber(Smartmeter grabber) {
        this.grabber = grabber;
    }

    @FXML
    public void initialize() {
        statusLabel.textProperty().bind(dashboardModel.statusMessageProperty());

        // Voeg widgets toe aan de GUI als het model veranderd
        DashboardModel.getDashboardModel().getWidgets().addListener((ListChangeListener<DevicePanel>) change -> {
            while (change.next()) {
                for (DevicePanel widget : change.getAddedSubList()) {
                    widgets.getChildren().add(widget.getContent());
                    dashboardModel.setStatusMessage("Added "+widget.id);
                }
            }
        });

        try {
            var logManager = new LogManager(this.grabber);
            logs.getChildren().add(logManager.getView());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        dashboardModel.getGeneratedPowerSeries().setName("Generated Power");
        dashboardModel.getUsedPowerSeries().setName("Used Power");
        dashboardModel.getNetPowerSeries().setName("Net Power");

        // Voeg de data series toe aan de grafiek
        chart.getData().add(dashboardModel.getGeneratedPowerSeries());
        dashboardModel.getGeneratedPowerSeries().getNode().setStyle("-fx-stroke:#00ff00;");
        chart.getData().add(dashboardModel.getUsedPowerSeries());
        dashboardModel.getUsedPowerSeries().getNode().setStyle("-fx-stroke:#ff0000;");
        chart.getData().add(dashboardModel.getNetPowerSeries());
        dashboardModel.getNetPowerSeries().getNode().setStyle("-fx-stroke:#000000;");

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
            dashboardModel.getNetPowerSeries().getData().add(new XYChart.Data<>(timestamp, generatedPower-usedPower));
        });

        // Voeg automatisch widget panels toe als we device-data events ontvangen
        grabber.currentEventProperty().addListener((obs, oud, nieuw) -> {
            if (nieuw == null) return;
            // Reageer enkel op device-data events
            if (!nieuw.getType().equals("device-data")) return;
            JSONObject json = new JSONObject(nieuw.getMessage());

            // Voeg niet toe als het er al in zit
            if (!dashboardModel.getWidgets().filtered((widgetPanel -> {
                return widgetPanel.id.equals(json.getString("id"));
            })).isEmpty()) return;

            DevicePanel panel;
            switch (json.getString("device-type")) {
                case ("Battery") -> panel = new BatteryPanel(json.getString("id"), grabber);
                case ("RobotVacuum") -> panel = new RobotVacuumPanel(json.getString("id"), grabber);
                case ("SolarPanels") -> panel = new SolarPanelsPanel(json.getString("id"), grabber);
                case ("WashingMachine") -> panel = new WashingMachinePanel(json.getString("id"), grabber);
                case null, default -> {
                    return;
                }
            }
            panel.createWidgetPanel();
            dashboardModel.getWidgets().add(panel);
        });
    }

    @FXML
    private void removeDevices(){
        dashboardModel.getWidgets().clear();
        widgets.getChildren().clear();
        dashboardModel.setStatusMessage("Removed devices");

        grabber.stopSmartmeter();
        grabber.startSmartmeter();
    }

    @FXML
    private void resetChart(){
        dashboardModel.getUsedPowerSeries().getData().clear();
        dashboardModel.getGeneratedPowerSeries().getData().clear();
        dashboardModel.getNetPowerSeries().getData().clear();
        baseTimestamp=System.currentTimeMillis();
        dashboardModel.setStatusMessage("Reset chart");
    }

    @FXML
    private void handleConnect(){
        final Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.initOwner(primaryStage);
        var dialogScene = new ConnectWindow(dialogStage,network);
        dialogStage.setScene(dialogScene);
        dialogStage.show();
    }
}
