package gui.devices;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;
import gui.grabber.Entity;
import javafx.collections.ObservableSet;
import org.json.JSONObject;

//Template-methode patroon
public abstract class Device extends EventPublisher implements EventListener, Runnable {

    private final String id;
    private final String deviceType;
    private volatile boolean state=false;

    private final Thread runningThread;
    private volatile boolean running;

    public Device(String id, String deviceType){
        this.id=id;
        this.deviceType=deviceType;

        EventBroker.getEventBroker().addEventListener("device-action",this);

        this.runningThread=new Thread(this,id+deviceType);
        runningThread.setDaemon(true);

    }

    @Override
    public void run() {
        while(running) {
            JSONObject json = new JSONObject();

            json.put("id", this.id);
            json.put("power", this.computePower());
            json.put("state", this.state);
            json.put("timestamp", System.currentTimeMillis());

            String tekst = json.toString();
            this.publishEvent(new Event("device-data", tekst));
            try {
                this.runningThread.sleep(1000);
            } catch (InterruptedException e) {
               System.out.println("Er is iets fout met " + this.id + this.deviceType);
               running=false;
            }
        }
    }
    public void startDevice() {
            running = true;
            runningThread.start();


    }

    @Override
    public void handleEvent(Event e) {
        JSONObject json = new JSONObject(e.getPayload());

        String  doel   = json.getString("targetId");
        long    tijd   = json.getLong("timestamp");
        String action = json.getString("action");
        if(doel.equals(this.id)){
            switch (action){
                case "start":this.state=true;
                case "stoo":this.state=false;
            }
        }
    }

    protected abstract double computePower();

    public String getId() {
        return id;
    }

    public boolean isOn() {
        return state;
    }

    @Override
    public void terminate() {
        running=false;
    }
}
