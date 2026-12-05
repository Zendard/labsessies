package gui.widgets;

import eventbroker.Event;
import gui.grabber.Smartmeter;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Widget die een thuisbatterij voorstelt (producer).
 * Aan = ontladen: levert stroom aan het huis. De vulling toont het geleverde vermogen.
 */
public class BatteryPanel extends DevicePanel {

    private static final double MAX_FILL_WIDTH = 117.0; // binnenbreedte van de behuizing
    private static final double MAX_POWER = 2000.0;

    @FXML
    private Rectangle fillRect;
    @FXML
    private Polygon bolt;
    @FXML
    private Label idLabel;
    @FXML
    private Label powerLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Button startButton;
    @FXML
    private Button stopButton;

    private FadeTransition boltBlink;

    public BatteryPanel(String id, Smartmeter smartmeter) {
        super(id, smartmeter);
    }

    @Override
    public BatteryPanel createWidgetPanel() {
        FXMLLoader loader = new FXMLLoader(BatteryPanel.class.getResource("Battery.fxml"));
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
        boltBlink = new FadeTransition(Duration.seconds(0.8), bolt);
        boltBlink.setFromValue(1.0);
        boltBlink.setToValue(0.3);
        boltBlink.setAutoReverse(true);
        boltBlink.setCycleCount(Animation.INDEFINITE);

        idLabel.setText("id: " + id);

        smartmeter.currentEventProperty().addListener((obs, oud, nieuw) -> verwerk(nieuw));
    }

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

    public void showData(boolean on, double power) {
        powerLabel.setText(String.format("%.0f W", power));
        fillRect.setWidth(MAX_FILL_WIDTH * Math.clamp(Math.abs(power) / MAX_POWER, 0, 1));
        startButton.setDisable(on);
        stopButton.setDisable(!on);

        if (on) {
            if (power > 0) {
                statusLabel.setText("Discharging");
                fillRect.setFill(Color.RED);
            } else {
                statusLabel.setText("Charging");
                fillRect.setFill(Color.LIMEGREEN);
            }
            bolt.setVisible(true);
            boltBlink.play();
        } else {
            statusLabel.setText("Idle");
            bolt.setVisible(false);
            boltBlink.stop();
        }
    }

    @FXML
    private void start() {
        smartmeter.sendAction(id, "start");
    }

    @FXML
    private void stop() {
        smartmeter.sendAction(id, "stop");
    }
}
