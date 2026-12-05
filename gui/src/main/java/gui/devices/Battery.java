package gui.devices;

import eventbroker.Event;
import eventbroker.EventBroker;
import org.json.JSONObject;

public class Battery extends Device {
    private float vermogenVerschil=0;
    private float opgeslagenEnergie=0;
    private static final float MAX_ENERGIE=20000;

    public Battery(String id) {
        super(id, "Battery");
        // Luister naar smartmeter-data events om vermogenVerschil te berekenen
        EventBroker.getEventBroker().addEventListener("smartmeter-data", this);
        this.setState(true);
    }

    @Override
    protected double computePower() {
        if (!isOn()){
            return 0;
        }
        if (opgeslagenEnergie>0 || vermogenVerschil>0) {
            // Negatief want we willen verbruiken bij overschot en afgeven bij tekort
            return -vermogenVerschil;
        }else{
            return 0;
        }
    }

    @Override
    public void handleEvent(Event e) {
        super.handleEvent(e);
        // Check of batterij aan staat
        if (!this.isOn())return;
        // Enkel geïnteresseerd in smartmeter-data events
        if (!e.getType().equals("smartmeter-data")) return;

        JSONObject json = new JSONObject(e.getMessage());
        int usedPower = json.getInt("used-power");
        int generatedPower= json.getInt("generated-power");

        // We willen het verbruik van de batterij zelf niet meerekenen, daarom - het vorige vermogenVerschil
        vermogenVerschil=generatedPower-usedPower+vermogenVerschil;
        // Opgeslagen energie moet tussen 0 en MAX_ENERGIE liggen
        opgeslagenEnergie=Math.clamp(opgeslagenEnergie+vermogenVerschil,0,MAX_ENERGIE);
    }
}
