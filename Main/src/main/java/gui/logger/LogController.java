package gui.logger;

import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class LogController {
    private final LogModel model;
    @FXML
    private ListView<String> listView;

    // Het model wordt meegegeven, de controller kent de LogManager niet.
    public LogController(LogModel model) {
        this.model = model;
    }

    @FXML
    public void initialize() {
        listView.setItems(model.getLogLijst());

        // Altijd naar de nieuwste regel scrollen.
        model.getLogLijst().addListener((ListChangeListener<String>) change -> {
            listView.scrollTo(model.getLogLijst().size() - 1);
        });
    }
}
