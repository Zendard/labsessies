package gui.grabber;

import javafx.application.Platform;

import javafx.beans.property.ObjectProperty;

import javafx.beans.property.SimpleObjectProperty;

import org.json.JSONObject;
import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;






public class Grabber implements EventListener {
    private final ObjectProperty<Event> currentEvent= new SimpleObjectProperty<>();

    //constructor van de Grabber die hem registreert bij de Eventbroker
    public Grabber() {

        EventBroker.getEventBroker().addEventListener(this);
    }
    /*
    verplichte methode die niets doet, wordt opgeroepen door broker bij stoppen, zou kunnen dienen om dingen weg te
    schrijven
    */
    @Override
    public void terminate() {}

    //haalt de inhoud van het huidige event
    public Event getCurrentEvent() {
        return currentEvent.get();
    }

    /*
    verandert de inhoud naar het huidige event, en doordat het een aanpassing is aan de property worden alle luisteraars
    direct op de hoogte gebracht
    */

    public void setCurrentEvent(Event currentEvent) {
        this.currentEvent.set(currentEvent);
    }
    //stuurt de handle van het evnet naar de javaFX thread
    public void handleEvent(Event e){
        System.out.println("GRABBER through call of handleEvent: " + e.getType() + " " + e.getPayload() + "");
        Platform.runLater(() -> {analyseEvent(e); setCurrentEvent(e);});
    }

    //haalt de JSON uit het event en steekt dat event in de inventory (deze is een hashset dus dubbels kunnen niet)
    protected void analyseEvent(Event e) {
        if(e.getType().equals("device-data")){
        JSONObject obj = new JSONObject(e.getPayload());
        String id = (String)obj.get("id");
        String deviceType = (String)obj.get("deviceType");
        Entity entity = new Entity();
        entity.setId(id);
        entity.setDeviceType(deviceType);
        Inventory.getInstance().addEntity(entity);}
    }
    //geeft de doos terug waar het event in zit zo kunnen anderen bindings maken op deze doos
    public ObjectProperty<Event> currentEventProperty(){
        return currentEvent;
    }
}
