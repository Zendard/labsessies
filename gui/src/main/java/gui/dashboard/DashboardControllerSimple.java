package gui.dashboard;


import javafx.fxml.FXML;
import javafx.scene.layout.HBox;

public class DashboardControllerSimple{
    private DashboardModel dashboardModel;
    private final static DashboardControllerSimple controller = new DashboardControllerSimple();
    @FXML
    private HBox placeholder;       // nieuw: hier komt de HBox uit de FXML in

    public static DashboardControllerSimple getController(){return controller;}
    void setDashboardModel(DashboardModel model){
        this.dashboardModel=model;
    }

    void initialize(){}
    public HBox getPlaceholder(){return placeholder;}
}
