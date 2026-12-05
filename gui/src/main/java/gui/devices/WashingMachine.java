package gui.devices;

public class WashingMachine extends Device {
    private volatile double vermogen = -2500; //negatief vermogen betekent verbruiker

    public WashingMachine(String id) {
        super(id, "WashingMachine");
    }

    @Override
    protected double computePower() {

        if (this.isOn()) {
            return this.vermogen;
        } else {
            return 0.0;
        }
    }

    public double getVermogen() {
        return vermogen;
    }

    public void setVermogen(double vermogen) {
        this.vermogen = vermogen;
    }
}
