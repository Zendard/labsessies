package gui.devices;

/** Consumer: verbruikt een klein vermogen zolang hij aan het kuisen is. */
public class RobotVacuum extends Device {
    private static final double VERMOGEN = -50; // negatief = verbruik

    public RobotVacuum(String id) {
        super(id, "RobotVacuum");
    }

    @Override
    protected double computePower() {
        return isOn() ? VERMOGEN : 0.0;
    }
}
