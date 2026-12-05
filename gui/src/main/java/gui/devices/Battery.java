package gui.devices;

/** Producer: levert stroom aan het huis zolang hij aan staat (= ontladen). */
public class Battery extends Device {
    private static final double VERMOGEN = 2000; // positief = productie

    public Battery(String id) {
        super(id, "Battery");
    }

    @Override
    protected double computePower() {
        return isOn() ? VERMOGEN : 0.0;
    }
}
