package gui.logger;

import eventbroker.Event;
import gui.grabber.Grabber;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Facade: zet model, view en controller samen en koppelt ze aan de Grabber.
public class LogManager {
    private static final DateTimeFormatter TIJD = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final LogModel model = new LogModel();
    private final Parent view;

    public LogManager(Grabber grabber) throws IOException {
        //view laden met een controller die het model meekrijgt (vóór load!)
        FXMLLoader loader = new FXMLLoader(LogManager.class.getResource("LogPane.fxml"));
        loader.setController(new LogController(model));
        view = loader.load();

        // luisteren naar de doos van de Grabber (loopt al op de FX-thread)
        grabber.currentEventProperty().addListener((obs, oud, nieuw) -> {
            if (nieuw != null) {
                model.addLog(formatteer(nieuw));
            }
        });
    }

    private String formatteer(Event e) {
        return "[" + LocalTime.now().format(TIJD) + "] " + e.getType() + "  " + e.getPayload();
    }

    public Parent getView() {
        return view;
    }
}
