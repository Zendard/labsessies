package gui.dashboard;

import gui.grabber.Entity;
import gui.grabber.Inventory;
import gui.grabber.Smartmeter;
import gui.widgets.BatteryPanel;
import gui.widgets.RobotVacuumPanel;
import gui.widgets.SolarPanelsPanel;
import gui.widgets.WashingMachinePanel;
import gui.widgets.DevicePanel;
import javafx.collections.SetChangeListener;

/*
 Brug tussen de Inventory (welke toestellen zijn er?) en het DashboardModel (welke widgets tonen we?).
 Voor elk nieuw ontdekt toestel maakt hij de juiste widget (Simple Factory) en zet die in het model.
 */
public class DashboardManager {
    private final Smartmeter smartmeter;

    public DashboardManager(Smartmeter smartmeter) {
        this.smartmeter = smartmeter;

        // 1. Toestellen die al ontdekt waren vóór deze manager bestond
        for (Entity entity : Inventory.getInstance().getDetectedEntities()) {
            voegWidgetToe(entity);
        }

        //Toestellen die later nog bijkomen
        //Cast nodig: addListener bestaat ook voor InvalidationListener -> lambda is anders dubbelzinnig.
        Inventory.getInstance().getDetectedEntities().addListener((SetChangeListener<Entity>) change -> {
            if (change.wasAdded()) {
                voegWidgetToe(change.getElementAdded());
            }
        });
    }

    //Kiest de widget op basis van deviceType, laadt de FXML en zet hem in het model.
    private void voegWidgetToe(Entity entity) {
        DevicePanel widget = switch (entity.getDeviceType()) {
            case "SolarPanels" -> new SolarPanelsPanel(entity.getId(), smartmeter);
            case "WashingMachine" -> new WashingMachinePanel(entity.getId(), smartmeter);
            case "Battery" -> new BatteryPanel(entity.getId(), smartmeter);
            case "RobotVacuum" -> new RobotVacuumPanel(entity.getId(), smartmeter);
            default -> null; // onbekend toestel: geen widget
        };
        if (widget == null) {
            System.out.println("Geen widget voor type " + entity.getDeviceType());
            return;
        }
        // createWidgetPanel() laadt de FXML; zonder dit is getContent() null
        DashboardModel.getDashboardModel().getWidgets().add(widget.createWidgetPanel());
    }
}
