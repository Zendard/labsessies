package gui.dashboard;


import gui.grabber.Grabber;
import gui.grabber.Smartmeter;
import gui.logger.LogManager;
import gui.widgets.*;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import org.json.JSONObject;

import java.io.IOException;

public class DashboardControllerSimple{

    private final static DashboardControllerSimple controller=new DashboardControllerSimple();
    private DashboardModel dashboardModel;
    private Smartmeter grabber;
    private int id=0;
    private final long baseTimestamp=System.currentTimeMillis();

    @FXML
    private LineChart<Integer,Integer> chart;
    @FXML
    private GridPane widgets;
    @FXML
    private Label statusLabel;
    @FXML
    private AnchorPane logs;

    public static DashboardControllerSimple getController(){return controller;}

    private DashboardControllerSimple(){
        this.setDashboardModel(DashboardModel.getDashboardModel());
    }

    public void setDashboardModel(DashboardModel model){
        this.dashboardModel=model;
    }

    public void setGrabber(Smartmeter grabber) {
        this.grabber= grabber;
    }
    @FXML
    public void initialize(){
        statusLabel.textProperty().bind(dashboardModel.statusMessageProperty());
        DashboardModel.getDashboardModel().getWidgets().addListener((ListChangeListener<WidgetPanel>) change -> {
            while (change.next()) {
                for (WidgetPanel widget : change.getAddedSubList()) {
                    widgets.add(widget.getContent(), (id-1)%4, (id-1)/4);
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

        // Voeg de data series toe aan de grafiek
        chart.getData().add(dashboardModel.getGeneratedPowerSeries());
        chart.getData().add(dashboardModel.getUsedPowerSeries());
        chart.getXAxis().setAutoRanging(true);
        chart.getYAxis().setAutoRanging(true);

        grabber.currentEventProperty().addListener((obs, oud, nieuw) -> {
            if (nieuw == null)return;
            // Enkel smartmeter-data event heeft gegevens voor grafiek
            if (!nieuw.getType().equals("smartmeter-data")) return;

            JSONObject json = new JSONObject(nieuw.getMessage());
            Integer usedPower= json.getInt("used-power");
            Integer generatedPower= json.getInt("generated-power");
            // Converteer naar relatieve tijd, anders heel lange x-as
            int timestamp= Math.toIntExact(json.getLong("timestamp") - baseTimestamp);

            // Voeg nieuwe gegevens toe aan de series
            dashboardModel.getGeneratedPowerSeries().getData().add(new XYChart.Data<>(timestamp,generatedPower));
            dashboardModel.getUsedPowerSeries().getData().add(new XYChart.Data<>(timestamp,usedPower));
        });

    }

    @FXML
    private void handleAddBattery(){
        dashboardModel.setStatusMessage("Added Battery");
        var battery = new BatteryPanel("B-"+id++,grabber);
        battery.createWidgetPanel();
       dashboardModel.getWidgets().add(battery) ;
    }
    @FXML
    private void handleAddRobotVacuum(){
        dashboardModel.setStatusMessage("Added Robot vacuum");
        var panel= new RobotVacuumPanel("RV-"+id++,grabber);
        panel.createWidgetPanel();
        dashboardModel.getWidgets().add(panel) ;
    }
    @FXML
    private void handleAddSolarPanel(){
        dashboardModel.setStatusMessage("Added Solar panel");
        var panel= new SolarPanelsPanel("SP-"+id++,grabber);
        panel.createWidgetPanel();
        dashboardModel.getWidgets().add(panel) ;
    }
    @FXML
    private void handleAddWashingMachine(){
        dashboardModel.setStatusMessage("Added Washing Machine");
        var panel= new WashingMachinePanel("WM-"+id++,grabber);
        panel.createWidgetPanel();
        dashboardModel.getWidgets().add(panel) ;
    }
}
