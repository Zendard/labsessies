package gui.devices;

public class RobotVacuum extends Device {
    private volatile double vermogen = -200; //negatief vermogen betekent verbruiker

    public RobotVacuum(String id) {
        super(id, "RobotVacuum");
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
