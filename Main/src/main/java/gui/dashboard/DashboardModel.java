package gui.dashboard;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import gui.widgets.DevicePanel;
import javafx.scene.chart.XYChart;

public class DashboardModel {
    //JavaFX Properties
    private final StringProperty statusMessage =
            new SimpleStringProperty("Dashboard ready");
    private final ObservableList<DevicePanel> widgets =
            FXCollections.observableArrayList();
    private final XYChart.Series<Integer, Integer> usedPowerSeries = new XYChart.Series<>();
    private final XYChart.Series<Integer, Integer> generatedPowerSeries = new XYChart.Series<>();
    private final XYChart.Series<Integer, Integer> netPowerSeries = new XYChart.Series<>();

    private final static DashboardModel model = new DashboardModel();

    public static DashboardModel getDashboardModel() {
        return model;
    }

    public StringProperty statusMessageProperty() {
        return statusMessage;
    }

    public String getStatusMessage() {
        return statusMessage.get();
    }

    public void setStatusMessage(String newMessage) {
        statusMessage.set(newMessage);
    }

    public ObservableList<DevicePanel> getWidgets() {
        return widgets;
    }

    public XYChart.Series<Integer, Integer> getUsedPowerSeries() {
        return usedPowerSeries;
    }

    public XYChart.Series<Integer, Integer> getGeneratedPowerSeries() {
        return generatedPowerSeries;
    }

    public XYChart.Series<Integer, Integer> getNetPowerSeries() {
        return netPowerSeries;
    }


}
