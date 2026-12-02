package gui.logger;

import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class LogController {
    @FXML
    private ListView<String> listView;

    private final LogModel model;

    //het model wordt meegegeven, de controller kent de LogManager niet.
    public LogController(LogModel model) {
        this.model = model;
    }

    // Loopt aan het einde van load()
    @FXML
    public void initialize() {
        listView.setItems(model.getLogLijst());

        // Extra: altijd naar de nieuwste regel scrollen.
        model.getLogLijst().addListener((ListChangeListener<String>) change ->
                listView.scrollTo(model.getLogLijst().size() - 1));
    }
}
