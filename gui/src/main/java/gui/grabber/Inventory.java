package gui.grabber;

import javafx.collections.FXCollections;
import javafx.collections.ObservableSet;

import java.util.HashSet;

public class Inventory {

    private static final Inventory instance = new Inventory();
    final ObservableSet<Entity> detectedEntities;

    private Inventory() {
        detectedEntities = FXCollections.observableSet(new HashSet<>());
    }

    public static Inventory getInstance() {
        return instance;
    }

    public void addEntity(Entity entity) {
        this.detectedEntities.add(entity);
    }

    public ObservableSet<Entity> getDetectedEntities() {
        return detectedEntities;
    }
}
