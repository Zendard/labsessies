package gui.widgets;

import eventbroker.Event;
import gui.grabber.Smartmeter;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UncheckedIOException;

public class SolarPanelsPanel extends DevicePanel {
    // Maximaal vermogen van de simulatie (5000 W * 1.5), voor de balk.
    private static final double MAX_POWER = 7500.0;

    private static final Color DAY_SKY = Color.web("#bfe3ff");
    private static final Color NIGHT_SKY = Color.web("#1d2a44");
    private static final Color PANEL_ON = Color.web("#2b6cb0");
    private static final Color PANEL_OFF = Color.web("#2b4c7e");

    @FXML
    private Rectangle sky;
    @FXML
    private Group sun;
    @FXML
    private Polygon panel;
    @FXML
    private Line glare;
    @FXML
    private Circle ledLight;
    @FXML
    private Label idLabel;
    @FXML
    private Label powerLabel;
    @FXML
    private ProgressBar outputBar;
    @FXML
    private Label statusLabel;
    @FXML
    private Button startButton;
    @FXML
    private Button stopButton;

    private RotateTransition sunSpin;
    private FadeTransition glareBlink;

    public SolarPanelsPanel(String id, Smartmeter smartmeter) {
        super(id, smartmeter);
    }

    @Override
    public SolarPanelsPanel createWidgetPanel() {
        FXMLLoader loader = new FXMLLoader(SolarPanelsPanel.class.getResource("SolarPanels.fxml"));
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
        // Zon draait traag rond zolang er productie is
        sunSpin = new RotateTransition(Duration.seconds(12), sun);
        sunSpin.setByAngle(360);
        sunSpin.setCycleCount(Animation.INDEFINITE);
        sunSpin.setInterpolator(Interpolator.LINEAR);

        // Glans op het paneel pulseert zachtjes
        glareBlink = new FadeTransition(Duration.seconds(1.5), glare);
        glareBlink.setFromValue(0.15);
        glareBlink.setToValue(0.6);
        glareBlink.setAutoReverse(true);
        glareBlink.setCycleCount(Animation.INDEFINITE);

        // Hier zijn id en smartmeter al gekend (constructor liep vóór load())
        // en zijn de @FXML-velden ingevuld. In de constructor zouden die nog null zijn.
        showId(id);

        // Luisteren naar alle events die de Smartmeter (= Grabber) binnenkrijgt.
        // Geen runLater nodig: de Grabber zet currentEvent al op de FX-thread.
        smartmeter.currentEventProperty().addListener((obs, oud, nieuw) -> verwerk(nieuw));
    }

    // Enkel device-data van MIJN toestel gebruiken; rest negeren.
    private void verwerk(Event event) {
        if (event == null || !event.getType().equals("device-data")) return;
        JSONObject json = new JSONObject(event.getPayload());

        if (!json.getString("id").equals(id)) return;
        showData(json.getBoolean("state"), json.getDouble("power"));
    }

    public void showId(String id) {
        idLabel.setText("id: " + id);
    }

    public void showData(boolean on, double power) {
        powerLabel.setText(String.format("%.0f W", power));
        outputBar.setProgress(Math.clamp(power / MAX_POWER, 0, 1));

        if (on) {
            sky.setFill(DAY_SKY);
            panel.setFill(PANEL_ON);
            sun.setVisible(true);
            ledLight.setFill(Color.LIMEGREEN);
            statusLabel.setText("Producing");
            sunSpin.play();
            glareBlink.play();
        } else {
            sky.setFill(NIGHT_SKY);
            panel.setFill(PANEL_OFF);
            sun.setVisible(false);
            ledLight.setFill(Color.RED);
            statusLabel.setText("Off");
            sunSpin.stop();
            glareBlink.stop();
            glare.setOpacity(0);
        }
        startButton.setDisable(on);
        stopButton.setDisable(!on);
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
