package widgets;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Widget die een wasmachine voorstelt. Laadt zijn eigen WashingMachineWidget.fxml;
 * de root daarvan komt in getContent() terecht.
 */
public class WashingMachineWidget extends WidgetPanel {

    @FXML private Group drum;
    @FXML private Arc water;
    @FXML private Circle ledLight;
    @FXML private ComboBox<String> programBox;
    @FXML private Label statusLabel;
    @FXML private Button startButton;
    @FXML private Button stopButton;

    private RotateTransition spin;

    @Override
    public WashingMachineWidget createWidgetPanel() {
        FXMLLoader loader = new FXMLLoader(WashingMachineWidget.class.getResource("WashingMachineWidget.fxml"));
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
        programBox.getItems().addAll("Cotton 40°", "Synthetics 30°", "Wool 20°", "Quick 15 min");

        // Trommel blijft ronddraaien zolang de machine aan staat
        spin = new RotateTransition(Duration.seconds(1), drum);
        spin.setByAngle(360);
        spin.setCycleCount(Animation.INDEFINITE);
        spin.setInterpolator(Interpolator.LINEAR);
    }

    @FXML
    private void start() {
        String program = programBox.getValue();
        if (program == null) {
            statusLabel.setText("Choose a program first");
            return;
        }
        statusLabel.setText("Running: " + program);
        programBox.setDisable(true);
        startButton.setDisable(true);
        stopButton.setDisable(false);

        ledLight.setFill(Color.LIMEGREEN);
        water.setVisible(true);
        spin.play();
    }

    @FXML
    private void stop() {
        statusLabel.setText("Stopped");
        programBox.setDisable(false);
        startButton.setDisable(false);
        stopButton.setDisable(true);

        ledLight.setFill(Color.RED);
        water.setVisible(false);
        spin.stop();
    }
}
