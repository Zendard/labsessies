package gui.grabber;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import org.json.JSONObject;


public class Grabber implements EventListener {
    private final ObjectProperty<Event> currentEvent = new SimpleObjectProperty<>();

    // Constructor van de Grabber die hem registreert bij de Eventbroker
    public Grabber() {
        EventBroker.getEventBroker().addEventListener(this);
    }

    // Verplichte methode die niets doet,
    // wordt opgeroepen door broker bij stoppen,
    // zou kunnen dienen om dingen weg te schrijven
    @Override
    public void terminate() {
    }

    // Haalt de inhoud van het huidige event
    public Event getCurrentEvent() {
        return currentEvent.get();
    }

    // Verandert de inhoud naar het huidige event,
    // en doordat het een aanpassing is aan de property
    // worden alle luisteraars direct op de hoogte gebracht
    public void setCurrentEvent(Event currentEvent) {
        this.currentEvent.set(currentEvent);
    }

    // Stuurt de handle van het event naar de javaFX thread
    public void handleEvent(Event e) {
        Platform.runLater(() -> {
            analyseEvent(e);
            setCurrentEvent(e);
        });
    }

    // Haalt de JSON uit het event en steekt de bijbehorende device in de inventory (deze is een hashset dus dubbels kunnen niet)
    protected void analyseEvent(Event e) {
        if (e.getType().equals("device-data")) {
            JSONObject obj = new JSONObject(e.getPayload());
            String id = (String) obj.get("id");
            String deviceType = (String) obj.get("device-type");
            Entity entity = new Entity(deviceType, id);
            Inventory.getInstance().addEntity(entity);
        }
    }

    // Geeft de doos terug waar het event in zit zo kunnen anderen bindings maken op deze doos
    public ObjectProperty<Event> currentEventProperty() {
        return currentEvent;
    }
}
