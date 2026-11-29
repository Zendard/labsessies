package widgets;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Widget die een robotstofzuiger voorstelt. Laadt zijn eigen RobotVacuumWidget.fxml;
 * de root daarvan komt in getContent() terecht.
 */
public class RobotVacuumWidget extends WidgetPanel {

    private static final double DRIVE_DISTANCE = 95.0; // hoe ver de robot naar rechts rijdt

    @FXML private Group robot;
    @FXML private Group brush;
    @FXML private Circle led;
    @FXML private Label statusLabel;
    @FXML private Label roomsLabel;

    private int roomsCleaned = 0;
    private TranslateTransition drive;
    private RotateTransition brushSpin;

    @Override
    public RobotVacuumWidget createWidgetPanel() {
        FXMLLoader loader = new FXMLLoader(RobotVacuumWidget.class.getResource("RobotVacuumWidget.fxml"));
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
        // Heen en weer rijden over de vloer
        drive = new TranslateTransition(Duration.seconds(1.5), robot);
        drive.setFromX(0);
        drive.setToX(DRIVE_DISTANCE);
        drive.setAutoReverse(true);
        drive.setCycleCount(Animation.INDEFINITE);

        // Zijborstel draait rond
        brushSpin = new RotateTransition(Duration.seconds(0.4), brush);
        brushSpin.setByAngle(360);
        brushSpin.setCycleCount(Animation.INDEFINITE);
        brushSpin.setInterpolator(Interpolator.LINEAR);
    }

    @FXML
    private void clean() {
        if (drive.getStatus() != Animation.Status.RUNNING) {
            roomsCleaned++;
            roomsLabel.setText("Rooms cleaned: " + roomsCleaned);
        }
        statusLabel.setText("Cleaning");
        led.setFill(Color.LIMEGREEN);
        drive.play();
        brushSpin.play();
    }

    @FXML
    private void pause() {
        statusLabel.setText("Paused");
        led.setFill(Color.ORANGE);
        drive.pause();
        brushSpin.pause();
    }

    @FXML
    private void dock() {
        statusLabel.setText("Docked");
        led.setFill(Color.DODGERBLUE);
        drive.stop();
        brushSpin.stop();

        // Rustig terugrijden naar het laadstation
        TranslateTransition home = new TranslateTransition(Duration.seconds(0.8), robot);
        home.setToX(0);
        home.play();
    }
}
