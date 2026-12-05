package gui.devices;

import eventbroker.Event;
import eventbroker.EventBroker;
import org.json.JSONObject;

public class Battery extends Device {
    private static final float MAX_ENERGIE = 200000;
    private float vermogenVerschil;
    private float opgeslagenEnergie;

    public Battery(final String id) {
        super(id, "Battery");
        // Luister naar smartmeter-data events om vermogenVerschil te berekenen
        EventBroker.getEventBroker().addEventListener("smartmeter-data", this);
        setState(true);
    }

    @Override
    protected double computePower() {
        if (!this.isOn()) {
            return 0;
        }
        final boolean magOpladen = (0 < vermogenVerschil && Battery.MAX_ENERGIE > (opgeslagenEnergie));
        final boolean magDischargen = (0 < (opgeslagenEnergie) && 0 > vermogenVerschil);
        if (magOpladen || magDischargen) {
            // Negatief want we willen verbruiken bij overschot en afgeven bij tekort
            return -this.vermogenVerschil;
        } else {
            return 0;
        }
    }

    @Override
    public void handleEvent(final Event e) {
        super.handleEvent(e);
        // Check of batterij aan staat
        if (!isOn()) return;
        // Enkel geïnteresseerd in smartmeter-data events
        if (!"smartmeter-data".equals(e.getType())) return;

        final JSONObject json = new JSONObject(e.getMessage());
        final int usedPower = json.getInt("used-power");
        final int generatedPower = json.getInt("generated-power");

        this.vermogenVerschil = generatedPower - usedPower;
        // Opgeslagen energie moet tussen 0 en MAX_ENERGIE liggen
        this.opgeslagenEnergie = Math.clamp(this.opgeslagenEnergie + this.vermogenVerschil, 0, Battery.MAX_ENERGIE);
    }
}
