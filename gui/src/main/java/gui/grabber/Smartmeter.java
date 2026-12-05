package gui.grabber;

import eventbroker.Event;
import eventbroker.EventPublisher;
import gui.logger.LogManager;
import org.json.JSONObject;

import java.util.concurrent.ConcurrentHashMap;

public class Smartmeter extends Grabber implements Runnable {
    // Threadsafe hashmap
    private final ConcurrentHashMap<String, Double> vermogenPerDevice = new ConcurrentHashMap<>();
    private Thread runningThread = new Thread(this, "smartmeter");
    private final EventPublisher publisher = new EventPublisher();
    private volatile boolean running = false;

    public Smartmeter() {
        this.runningThread.setDaemon(true);
    }

    @Override
    protected void analyseEvent(Event event) {
        // Analyseer event in Grabber (onbekende entity toevoegen aan inventory)
        super.analyseEvent(event);
        // Analyseer enkel device-data events
        if (!event.getType().equals("device-data")) return;

        JSONObject json = new JSONObject(event.getPayload());
        Double power = json.getDouble("power");
        String id = json.getString("id");

        // Negeer batterijen voor vermogens
        if (!json.getString("device-type").equals("Battery")) {
            vermogenPerDevice.put(id, power);
        }
    }

    public double getTotalLoad() {
        double som = 0;
        for (Double vermogen : vermogenPerDevice.values()) {
            if (vermogen < 0) {
                // Vermogen is negatief en totale load positief
                som -= vermogen;
            }
        }
        return som;
    }

    public double getPVGeneration() {
        double som = 0;
        for (Double vermogen : vermogenPerDevice.values()) {
            if (vermogen > 0) {
                som += vermogen;
            }
        }
        return som;
    }

    // Periodisch totale verbruik en productie publishen
    @Override
    public void run() {
        while (running) {
            JSONObject json = new JSONObject();
            json.put("used-power", this.getTotalLoad());
            json.put("generated-power", this.getPVGeneration());
            json.put("timestamp", System.currentTimeMillis());
            json.put("smartmeter-state",running);

            String tekst = json.toString();
            this.publisher.publishEvent(new Event("smartmeter-data", tekst));
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                LogManager.error("Er is iets fout met de smartmeter");
                running = false;
            }
        }
    }

    public void startSmartmeter() {
        this.running = true;
        Inventory.getInstance().addEntity(new Entity("SmartMeter","SM"));
        this.runningThread = new Thread(this, "smartmeter");
        this.runningThread.start();
    }

    @Override
    public void terminate() {
        this.running = false;
        try {
            this.runningThread.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendAction(String id, String action) {
        JSONObject json = new JSONObject();
        json.put("targetId", id);
        json.put("action", action);
        json.put("timestamp", System.currentTimeMillis());

        String tekst = json.toString();
        this.publisher.publishEvent(new Event("device-action", tekst));
    }
}
