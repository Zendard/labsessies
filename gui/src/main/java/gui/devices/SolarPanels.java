package gui.devices;

public class SolarPanels extends Device {
    public SolarPanels(String id) {
        super(id, "SolarPanels");
        this.setState(true);
    }

    @Override
    protected double computePower() {
        if (this.isOn()) {
            return this.ogenblikkelijkVermogen();
        } else {
            return 0.0;
        }
    }

    private double ogenblikkelijkVermogen() {
        double gemiddeldVermogenZonnepaneel = 5000;
        return gemiddeldVermogenZonnepaneel * (Math.random() + 0.5);
    }
}
