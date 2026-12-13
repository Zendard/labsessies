package gui.widgets;

import eventbroker.Event;
import gui.grabber.Smartmeter;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UncheckedIOException;

public class WindTurbinePanel extends DevicePanel {
    // Maximaal vermogen van de simulatie (3000 W * 1.5), voor de balk.
    private static final double MAX_POWER = 4500.0;

    private static final Color DAY_SKY = Color.web("#bfe3ff");
    private static final Color NIGHT_SKY = Color.web("#1d2a44");

    @FXML
    private Rectangle sky;
    @FXML
    private Group rotor;
    @FXML
    private Group clouds;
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

    private RotateTransition rotorSpin;
    private TranslateTransition cloudDrift;

    public WindTurbinePanel(String id, Smartmeter smartmeter) {
        super(id, smartmeter);
    }

    @Override
    public WindTurbinePanel createWidgetPanel() {
        FXMLLoader loader = new FXMLLoader(WindTurbinePanel.class.getResource("WindTurbine.fxml"));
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
        // Wieken draaien rond de naaf zolang er productie is
        rotorSpin = new RotateTransition(Duration.seconds(2), rotor);
        rotorSpin.setByAngle(360);
        rotorSpin.setCycleCount(Animation.INDEFINITE);
        rotorSpin.setInterpolator(Interpolator.LINEAR);

        // Wolken drijven heen en weer met de wind
        cloudDrift = new TranslateTransition(Duration.seconds(4), clouds);
        cloudDrift.setFromX(0);
        cloudDrift.setToX(25);
        cloudDrift.setAutoReverse(true);
        cloudDrift.setCycleCount(Animation.INDEFINITE);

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
        double fractie = Math.clamp(power / MAX_POWER, 0, 1);
        powerLabel.setText(String.format("%.0f W", power));
        outputBar.setProgress(fractie);

        if (on) {
            sky.setFill(DAY_SKY);
            clouds.setVisible(true);
            ledLight.setFill(Color.LIMEGREEN);
            statusLabel.setText("Producing");
            // Meer vermogen = sneller draaien
            rotorSpin.setRate(0.5 + 2 * fractie);
            rotorSpin.play();
            cloudDrift.play();
        } else {
            sky.setFill(NIGHT_SKY);
            clouds.setVisible(false);
            ledLight.setFill(Color.RED);
            statusLabel.setText("Off");
            rotorSpin.stop();
            cloudDrift.stop();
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
