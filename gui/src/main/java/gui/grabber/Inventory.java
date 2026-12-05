package gui.grabber;

import javafx.collections.FXCollections;
import javafx.collections.ObservableSet;

import java.util.HashSet;

public class Inventory {

    final ObservableSet<Entity> detectedEntities;

    private static final Inventory instance = new Inventory();

    private Inventory() {
        detectedEntities = FXCollections.observableSet(new HashSet<>());
    }

    public void addEntity(Entity entity) {
        this.detectedEntities.add(entity);
    }

    public ObservableSet<Entity> getDetectedEntities() {
        return detectedEntities;
    }

    public static Inventory getInstance() {
        return instance;
    }
}
