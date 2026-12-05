package gui.dashboard;

import gui.MainWindow;
import gui.grabber.Smartmeter;
import gui.widgets.WidgetPanel;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;
import gui.widgets.DevicePanel;
import javafx.stage.Stage;
import network.Network;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;

public class DashboardPanel extends WidgetPanel implements PropertyChangeListener {
    private DashboardControllerSimple controller;
    private DashboardModel model;
    private AnchorPane content;

    public void createDashboardPanel(Smartmeter grabber, Network network, Stage primaryStage) {
        //controller en model koppelen
        this.setController(DashboardControllerSimple.getController());
        this.setModel(DashboardModel.getDashboardModel());
        this.getController().setDashboardModel(this.getModel());
        this.getController().setGrabber(grabber);
        this.getController().setNetwork(network);
        this.getController().setPrimaryStage(primaryStage);

        //FXMLLOADER aanmaken
        FXMLLoader loader = new FXMLLoader();
        // FXML-bestand inladen
        loader.setController(DashboardControllerSimple.getController());
        loader.setLocation(MainWindow.class.getResource("Dashboard.fxml"));
        try {
            this.setContent(loader.load());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.getController().initialize();
    }

    //getter- en setter controller
    public void setController(DashboardControllerSimple controller){this.controller=controller;}
    public DashboardControllerSimple getController(){return this.controller;}

    //getter en setter model
    public void setModel(DashboardModel model){this.model=model;}
    public DashboardModel getModel(){return this.model;}

    @Override
    public void propertyChange(PropertyChangeEvent propertyChangeEvent) {

    }
}
