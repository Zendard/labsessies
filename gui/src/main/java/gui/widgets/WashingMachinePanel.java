package gui.widgets;

import eventbroker.Event;
import gui.grabber.Smartmeter;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Widget die een wasmachine voorstelt. Laadt zijn eigen WashingMachine.fxml;
 * de root daarvan komt in getContent() terecht.
 *
 * Enkel VIEW: toont wat het toestel meldt via device-data (single source of truth).
 * De knoppen sturen enkel een verzoek (device-action) via de Smartmeter.
 */
public class WashingMachinePanel extends WidgetPanel {
    @FXML private Group drum;
    @FXML private Arc water;
    @FXML private Circle ledLight;
    @FXML private Label idLabel;
    @FXML private Label powerLabel;
    @FXML private Label statusLabel;
    @FXML private Button startButton;
    @FXML private Button stopButton;

    private RotateTransition spin;

    private final String id;
    private final Smartmeter smartmeter;

    public WashingMachinePanel(String id, Smartmeter smartmeter) {
        this.id = id;
        this.smartmeter = smartmeter;
    }

    @Override
    public WashingMachinePanel createWidgetPanel() {
        FXMLLoader loader = new FXMLLoader(WashingMachinePanel.class.getResource("WashingMachine.fxml"));
        loader.setController(this);
        try {
            setContent(loader.load());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return this;
    }

    @FXML
    private void initialize() {
        // Trommel blijft ronddraaien zolang de machine aan staat
        spin = new RotateTransition(Duration.seconds(1), drum);
        spin.setByAngle(360);
        spin.setCycleCount(Animation.INDEFINITE);
        spin.setInterpolator(Interpolator.LINEAR);

        idLabel.setText("id: " + id);

        // Geen runLater nodig: de Grabber zet currentEvent al op de FX-thread.
        smartmeter.currentEventProperty().addListener((obs, oud, nieuw) -> verwerk(nieuw));
    }

    /** Enkel device-data van MIJN toestel gebruiken; al de rest negeren. */
    private void verwerk(Event event) {
        if (event == null || !event.getType().equals("device-data")) {
            return;
        }
        JSONObject json = new JSONObject(event.getPayload());
        if (!json.getString("id").equals(id)) {
            return;
        }
        showData(json.getBoolean("state"), json.getDouble("power"));
    }

    /**
     * Past de tekening aan aan de laatst ontvangen device-data.
     *
     * @param on    state uit de device-data
     * @param power power uit de device-data (W, negatief = verbruik)
     */
    public void showData(boolean on, double power) {
        powerLabel.setText(String.format("%.0f W", Math.abs(power)));
        startButton.setDisable(on);
        stopButton.setDisable(!on);

        if (on) {
            statusLabel.setText("Running");
            ledLight.setFill(Color.LIMEGREEN);
            water.setVisible(true);
            spin.play();
        } else {
            statusLabel.setText("Off");
            ledLight.setFill(Color.RED);
            water.setVisible(false);
            spin.stop();
        }
    }

    @FXML
    private void start() {
        // Enkel een VERZOEK: de view past zich pas aan als het toestel state=true meldt.
        smartmeter.sendAction(id, "start");
    }

    @FXML
    private void stop() {
        smartmeter.sendAction(id, "stop");
    }
}
