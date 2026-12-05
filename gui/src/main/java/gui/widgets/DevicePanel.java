package gui.widgets;

import gui.grabber.Smartmeter;

public class DevicePanel extends WidgetPanel {
    public final String id;
    final Smartmeter smartmeter;

    public DevicePanel(String id, Smartmeter smartmeter) {
        this.id = id;
        this.smartmeter = smartmeter;
    }

    @Override
    public DevicePanel createWidgetPanel() {
        return null;
    }
}
