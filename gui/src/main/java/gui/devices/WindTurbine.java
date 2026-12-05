package gui.devices;

public class WindTurbine extends Device {
    public WindTurbine(String id) {
        super(id, "WindTurbine");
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
        double gemiddeldVermogenWindmolen = 3000;
        return gemiddeldVermogenWindmolen * (Math.random() + 0.5);
    }
}
