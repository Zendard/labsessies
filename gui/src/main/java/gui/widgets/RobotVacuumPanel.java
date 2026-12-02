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
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import org.json.JSONObject;

import java.io.IOException;
import java.io.UncheckedIOException;

public class RobotVacuumPanel extends WidgetPanel {

    private static final double DRIVE_DISTANCE = 95.0;

    @FXML private Group robot;
    @FXML private Group brush;
    @FXML private Circle led;
    @FXML private Label idLabel;
    @FXML private Label powerLabel;
    @FXML private Label statusLabel;
    @FXML private Button startButton;
    @FXML private Button stopButton;

    private TranslateTransition drive;
    private RotateTransition brushSpin;

    private final String id;
    private final Smartmeter smartmeter;
    //constructor met id en smartmeter, worden pas bij initialize gekopelt om nullpointerexceptions te voorkomen
    public RobotVacuumPanel(String id, Smartmeter smartmeter) {
        this.id = id;
        this.smartmeter = smartmeter;
    }
    //we creëren de widget door de instructies uit een xml te halen, de loader bouwt hem dan.
    @Override
    public RobotVacuumPanel createWidgetPanel() {
        FXMLLoader loader = new FXMLLoader(RobotVacuumPanel.class.getResource("RobotVacuum.fxml"));
        loader.setController(this);
        try {
            setContent(loader.load());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return this;
    }
    //animatie worden gedefineert
    //we registreren de objecten  bij de smartmeter (ster van het netwerk)
    @FXML
    private void initialize() {
        drive = new TranslateTransition(Duration.seconds(1.5), robot);
        drive.setFromX(0);
        drive.setToX(DRIVE_DISTANCE);
        drive.setAutoReverse(true);
        drive.setCycleCount(Animation.INDEFINITE);

        brushSpin = new RotateTransition(Duration.seconds(0.4), brush);
        brushSpin.setByAngle(360);
        brushSpin.setCycleCount(Animation.INDEFINITE);
        brushSpin.setInterpolator(Interpolator.LINEAR);

        idLabel.setText("id: " + id);

        smartmeter.currentEventProperty().addListener((obs, oud, nieuw) -> verwerk(nieuw));
    }
    /*verwerken van event dat naar de panel gestuurd is, deze events komen van het device-object dat achter deze widget zit en geeft
    de nodige data die ons vertellen wat er gebeurt in het model
     */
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
    //verwerking van de data uit het "RobotVacuum-model"
    public void showData(boolean on, double power) {
        powerLabel.setText(String.format("%.0f W", Math.abs(power)));
        startButton.setDisable(on);
        stopButton.setDisable(!on);

        if (on) {
            statusLabel.setText("Cleaning");
            led.setFill(Color.LIMEGREEN);
            drive.play();
            brushSpin.play();
        } else if (drive.getStatus() == Animation.Status.RUNNING) {
            statusLabel.setText("Docked");
            led.setFill(Color.DODGERBLUE);
            drive.stop();
            brushSpin.stop();
            TranslateTransition home = new TranslateTransition(Duration.seconds(0.8), robot);
            home.setToX(0);
            home.play();
        } else {
            statusLabel.setText("Docked");
            led.setFill(Color.DODGERBLUE);
        }
    }
    //het resp. opstarten en afsluiten van het echte toestel via een bericht via de smartmeter
    @FXML
    private void start() {
        smartmeter.sendAction(id, "start");
    }

    @FXML
    private void stop() {
        smartmeter.sendAction(id, "stop");
    }
}
