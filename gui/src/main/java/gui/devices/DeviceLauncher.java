package gui.devices;

import eventbroker.EventBroker;
import network.Network;

import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Start toestellen zonder GUI in een EIGEN JVM (eigen EventBroker) en verbindt met de SmartMeter.
 * <p>
 * Program arguments: poort type id [type id ...]
 * Voorbeeld:         5000 SolarPanels pv1 WashingMachine wm1
 * <p>
 * Eerst de SmartMeter-GUI starten en inloggen op die poort, daarna deze launcher.
 */
public class DeviceLauncher {

    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length < 3 || args.length % 2 == 0) {
            System.out.println("Gebruik: poort type id [type id ...]   bv. 5000 SolarPanels pv1 WashingMachine wm1");
            return;
        }
        int poort = Integer.parseInt(args[0]);

        // 1. Eigen broker starten: anders worden events nooit verwerkt
        EventBroker.getEventBroker().start();

        // 2. Als CLIENT verbinden met de SmartMeter (die is de server)
        Network network = new Network();
        try {
            network.connect(InetAddress.getByName("localhost"), poort);
        } catch (RuntimeException e) {
            System.out.println("Kan niet verbinden met de SmartMeter op poort " + poort
                    + ". Draait de GUI en ben je ingelogd?");
            EventBroker.getEventBroker().stop();
            return;
        }
        System.out.println("Verbonden met SmartMeter op poort " + poort);

        // 3. Toestellen maken en starten (pas NA connect, anders gaan de eerste berichten verloren)
        List<Device> devices = new ArrayList<>();
        for (int i = 1; i + 1 < args.length; i += 2) {
            String type = args[i];
            String id = args[i + 1];
            Device device = switch (type) {
                case "SolarPanels" -> new SolarPanels(id);
                case "WashingMachine" -> new WashingMachine(id);
                //case "Battery" -> new Battery(id);
                //case "RobotVacuum" -> new RobotVacuum(id);
                default -> throw new IllegalArgumentException("Onbekend type " + type);
            };
            device.startDevice();
            devices.add(device);
            System.out.println("Gestart: " + type + " " + id);
        }

        // 4. Wachten: de toestel-threads zijn daemon -> zonder dit stopt de JVM meteen
        System.out.println("Druk op Enter om te stoppen...");
        new Scanner(System.in).nextLine();

        // 5. Netjes afsluiten
        for (Device device : devices) {
            device.terminate();
        }
        network.terminate();
        EventBroker.getEventBroker().stop();
        System.out.println("Toestellen gestopt.");
    }
}
