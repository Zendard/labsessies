package gui.dashboard;

import gui.MainWindow;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;
import gui.widgets.BatteryPanel;
import gui.widgets.RobotVacuumPanel;
import gui.widgets.WashingMachinePanel;
import gui.widgets.WidgetPanel;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;

public class DashboardPanel extends WidgetPanel implements PropertyChangeListener {
    private DashboardControllerSimple controller;
    private DashboardModel model;
    private AnchorPane content;

    public void createDashboardPanel() {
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
        //controller en model koppelen
        this.setController(DashboardControllerSimple.getController());
        this.setModel(DashboardModel.getDashboardModel());
        //de placeholder widget laten luisteren naar de observerlijst
        DashboardModel.getDashboardModel().getWidgets().addListener((ListChangeListener<WidgetPanel>) change -> {
            while (change.next()) {
                for (WidgetPanel widget : change.getAddedSubList()) {
                    controller.getPlaceholder().getChildren().add(widget.getContent() );
                }
            }
        });

        //widgets toevoegen
        DashboardModel.getDashboardModel().getWidgets().add(new BatteryPanel().createWidgetPanel());
        DashboardModel.getDashboardModel().getWidgets().add(new RobotVacuumPanel().createWidgetPanel());
        // test-widget weg: WashingMachinePanel heeft nu (id, smartmeter) nodig -> komt via DashboardManager (stap 4)
        // DashboardModel.getDashboardModel().getWidgets().add(new WashingMachinePanel().createWidgetPanel());
    }
    //getter- en setter-methode voor content
    /*
    public void setContent(AnchorPane content) {
        this.content = content;
    }

    public AnchorPane getContent() {
        return content;
    }
    */
    //getter- en setter controller
    public void setController(DashboardControllerSimple controller){this.controller=controller;}
    public DashboardControllerSimple getController(){return this.controller;}

    //getter en setter model
    public void setModel(DashboardModel model){this.model=model;}
    public DashboardModel getModel(){return this.model;}

    @Override
    public void propertyChange(PropertyChangeEvent propertyChangeEvent) {
        System.out.println("CHANGE VIEW!!!!");
    }
}
