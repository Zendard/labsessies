package gui.devices;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;
import gui.logger.LogManager;
import org.json.JSONObject;

//Template-methode patroon
public abstract class Device extends EventPublisher implements EventListener, Runnable {

    private final String id;
    private final String deviceType;
    private final Thread runningThread;
    private volatile boolean state = false;
    private volatile boolean running;

    public Device(String id, String deviceType) {
        this.id = id;
        this.deviceType = deviceType;

        EventBroker.getEventBroker().addEventListener("device-action", this);

        this.runningThread = new Thread(this, id + deviceType);
        runningThread.setDaemon(true);

    }

    @Override
    public void run() {
        while (running) {
            JSONObject json = new JSONObject();

            json.put("device-type", this.deviceType);
            json.put("id", this.id);
            json.put("power", this.computePower());
            json.put("state", this.state);
            json.put("timestamp", System.currentTimeMillis());

            String tekst = json.toString();
            this.publishEvent(new Event("device-data", tekst));
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                LogManager.error("Er is iets fout met " + this.id + this.deviceType);
                running = false;
            }
        }
    }

    public void startDevice() {
        running = true;
        runningThread.start();
    }

    @Override
    public void handleEvent(Event e) {
        // Behandel enkel device-action events
        if (!e.getType().equals("device-action")) return;

        JSONObject json = new JSONObject(e.getPayload());

        String doel = json.getString("targetId");
        String action = json.getString("action");

        if (doel.equals(this.id)) {
            switch (action) {
                case "start" -> this.state = true;
                case "stop" -> this.state = false;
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

    protected void setState(boolean state) {
        this.state = state;
    }

    @Override
    public void terminate() {
        setState(false);
        running = false;
    }
}
