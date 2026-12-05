package gui.widgets;

import eventbroker.Event;
import gui.grabber.Smartmeter;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UncheckedIOException;

public class SmartMeterPanel extends DevicePanel {
    private static final DropShadow GLOW = new DropShadow(18, Color.GOLD);

    @FXML
    private Polygon bolt;
    @FXML
    private Label idLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Button onButton;
    @FXML
    private Button offButton;

    public SmartMeterPanel(String id, Smartmeter smartmeter) {
        super(id, smartmeter);
    }

    @Override
    public SmartMeterPanel createWidgetPanel() {
        FXMLLoader loader = new FXMLLoader(SmartMeterPanel.class.getResource("SmartMeter.fxml"));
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
        idLabel.setText("id: " + id);

        // De Grabber zet currentEvent al op de FX-thread.
        smartmeter.currentEventProperty().addListener((obs, oud, nieuw) -> verwerk(nieuw));
    }

    // Luisteren naar smartmeter-data
    private void verwerk(Event event) {
        if (event == null || !event.getType().equals("smartmeter-data")) return;

        JSONObject json = new JSONObject(event.getPayload());

        showData(json.getBoolean("smartmeter-state"));
    }

    public void showData(boolean on) {
        onButton.setDisable(on);
        offButton.setDisable(!on);

        if (on) {
            statusLabel.setText("On");
            bolt.setFill(Color.GOLD);
            bolt.setEffect(GLOW);
        } else {
            statusLabel.setText("Off");
            bolt.setFill(Color.LIGHTGRAY);
            bolt.setEffect(null);
        }
    }

    @FXML
    private void switchOn() {
        smartmeter.startSmartmeter();
    }

    @FXML
    private void switchOff() {
        smartmeter.terminate();
        showData(false);
    }
}
