package gui.logger;

import eventbroker.Event;
import eventbroker.EventPublisher;
import gui.grabber.Grabber;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// Facade: zet model, view en controller samen en koppelt ze aan de Grabber.
public class LogManager {
    private static final DateTimeFormatter TIJD = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final EventPublisher publisher = new EventPublisher();
    private final LogModel model = new LogModel();
    private final Parent view;

    public LogManager(Grabber grabber) throws IOException {
        // View laden met een controller die het model meekrijgt (vóór load!)
        FXMLLoader loader = new FXMLLoader(LogManager.class.getResource("LogPane.fxml"));
        loader.setController(new LogController(model));
        view = loader.load();

        // Luisteren naar de doos van de Grabber (loopt al op de FX-thread)
        grabber.currentEventProperty().addListener((obs, oud, nieuw) -> {
            if (nieuw != null) {
                model.addLog(formatteer(nieuw));
            }
        });
    }

    public static void log(String message) {
        Event event = new Event("log", message);
        publisher.publishEvent(event);
        System.out.println("[LOG] " + message);
    }

    public static void warning(String message) {
        Event event = new Event("warning", message);
        publisher.publishEvent(event);
        System.err.println("[WARNING] " + message);
    }

    public static void error(String message) {
        Event event = new Event("error", message);
        publisher.publishEvent(event);
        System.err.println("[ERROR] " + message);
    }

    private String formatteer(Event e) {
        return "[" + LocalTime.now().format(TIJD) + "] " + e.getType() + "  " + e.getPayload();
    }

    public Parent getView() {
        return view;
    }
}
