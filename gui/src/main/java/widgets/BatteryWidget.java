package widgets;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Widget die een batterij voorstelt. Laadt zijn eigen BatteryWidget.fxml;
 * de root daarvan komt in getContent() terecht.
 */
public class BatteryWidget extends WidgetPanel {

    private static final double MAX_FILL_WIDTH = 117.0; // binnenbreedte van de behuizing

    @FXML private Rectangle fillRect;
    @FXML private Polygon bolt;
    @FXML private Label percentageLabel;
    @FXML private Label statusLabel;

    private int level = 80; // procent

    @Override
    public BatteryWidget createWidgetPanel() {
        FXMLLoader loader = new FXMLLoader(BatteryWidget.class.getResource("BatteryWidget.fxml"));
        loader.setController(this); // deze klasse is de controller -> @FXML-velden worden hier ingevuld
        try {
            setContent(loader.load());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return this;
    }

    // Wordt automatisch door FXMLLoader opgeroepen nadat de @FXML-velden ingevuld zijn
    @FXML
    private void initialize() {
        updateView();
    }

    @FXML
    private void charge() {
        level = Math.min(100, level + 10);
        statusLabel.setText(level == 100 ? "Full" : "Charging");
        bolt.setVisible(level < 100);
        updateView();
    }

    @FXML
    private void discharge() {
        level = Math.max(0, level - 10);
        statusLabel.setText(level == 0 ? "Empty" : "Discharging");
        bolt.setVisible(false);
        updateView();
    }

    private void updateView() {
        fillRect.setWidth(MAX_FILL_WIDTH * level / 100.0);
        if (level > 50) {
            fillRect.setFill(Color.LIMEGREEN);
        } else if (level > 20) {
            fillRect.setFill(Color.ORANGE);
        } else {
            fillRect.setFill(Color.RED);
        }
        percentageLabel.setText(level + " %");
    }

    public int getLevel() {
        return level;
    }
}
