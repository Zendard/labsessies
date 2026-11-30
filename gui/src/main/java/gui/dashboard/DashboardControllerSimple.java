package gui.dashboard;


import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class DashboardControllerSimple{

    private final static DashboardControllerSimple controller=new DashboardControllerSimple();
    private DashboardModel dashboardModel;
    @FXML
    private HBox placeholder;       // nieuw: hier komt de HBox uit de FXML in
    @FXML
    private Label statusLabel;
    public static DashboardControllerSimple getController(){return controller;}

    private DashboardControllerSimple(){

        this.setDashboardModel(DashboardModel.getDashboardModel());

    }

    private void setDashboardModel(DashboardModel model){
        this.dashboardModel=model;
    }
    @FXML
    public void initialize(){
        //statusLabel.
        statusLabel.textProperty().bind(dashboardModel.statusMessageProperty());
    }
    public HBox getPlaceholder(){return placeholder;}
    @FXML
    private void handleUpdateStatus(){dashboardModel.setStatusMessage("nieuw");}

}
