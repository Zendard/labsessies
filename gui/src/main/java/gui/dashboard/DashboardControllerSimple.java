package gui.dashboard;


import gui.grabber.Smartmeter;
import gui.logger.LogManager;
import gui.widgets.WidgetPanel;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.io.IOException;

public class DashboardControllerSimple{

    private final static DashboardControllerSimple controller=new DashboardControllerSimple();
    private DashboardModel dashboardModel;
    private Smartmeter smartmeter;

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

    public void setSmartmeter(Smartmeter smartmeter) {
        this.smartmeter= smartmeter;
    }
    @FXML
    public void initialize(){
        //statusLabel.
        statusLabel.textProperty().bind(dashboardModel.statusMessageProperty());
        DashboardModel.getDashboardModel().getWidgets().addListener((ListChangeListener<WidgetPanel>) change -> {
            while (change.next()) {
                for (WidgetPanel widget : change.getAddedSubList()) {
                    widgets.add(widget.getContent(), 0, 0);
                }
            }
        });

        try {
            var logManager = new LogManager(this.smartmeter);
            logs.getChildren().add(logManager.getView());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
