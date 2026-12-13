package gui.dashboard;

import gui.grabber.Entity;
import gui.grabber.Inventory;
import gui.grabber.Smartmeter;
import gui.logger.LogManager;
import gui.widgets.*;
import javafx.collections.SetChangeListener;

/*
 Brug tussen de Inventory (welke toestellen zijn er?) en het DashboardModel (welke widgets tonen we?).
 Voor elk nieuw ontdekt toestel maakt hij de juiste widget (Simple Factory) en zet die in het model.
 */
public class DashboardManager {
    private final Smartmeter smartmeter;

    public DashboardManager(Smartmeter smartmeter) {
        this.smartmeter = smartmeter;

        // Toestellen die al ontdekt waren vóór deze manager bestond
        for (Entity entity : Inventory.getInstance().getDetectedEntities()) {
            voegWidgetToe(entity);
        }

        // Toestellen die later nog bijkomen
        Inventory.getInstance().getDetectedEntities().addListener((SetChangeListener<Entity>) change -> {
            if (change.wasAdded()) {
                voegWidgetToe(change.getElementAdded());
            }
        });
    }

    //Kiest de widget op basis van deviceType, laadt de FXML en zet hem in het model.
    private void voegWidgetToe(Entity entity) {
        DevicePanel widget = switch (entity.deviceType()) {
            case "SolarPanels" -> new SolarPanelsPanel(entity.id(), smartmeter);
            case "WashingMachine" -> new WashingMachinePanel(entity.id(), smartmeter);
            case "WindTurbine" -> new WindTurbinePanel(entity.id(), smartmeter);
            case "RobotVacuum" -> new RobotVacuumPanel(entity.id(), smartmeter);
            case "SmartMeter" -> new SmartMeterPanel(entity.id(), smartmeter);
            default -> null; // onbekend toestel: geen widget
        };
        if (widget == null) {
            LogManager.error("Geen widget voor type " + entity.deviceType());
            return;
        }
        // createWidgetPanel() laadt de FXML; zonder dit is getContent() null
        DashboardModel.getDashboardModel().getWidgets().add(widget.createWidgetPanel());
    }
}
