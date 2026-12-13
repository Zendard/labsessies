package gui.devices;

import eventbroker.EventBroker;
import gui.logger.LogManager;
import network.Network;

import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Start toestellen zonder GUI in een EIGEN JVM (eigen EventBroker) en verbindt met de SmartMeter.
 * <p>
 * Program arguments: host poort type id [type id ...]
 * Voorbeeld: 127.0.0.1 5000 SolarPanels SP-1 WashingMachine WM-1
 * <p>
 * Eerst de SmartMeter-GUI starten en inloggen op die poort, daarna deze launcher.
 */
public class DeviceLauncher {

    static void main(String[] args) throws IOException, InterruptedException {
        if (args.length < 4 || (args.length - 2) % 2 != 0) {
            System.out.println(Arrays.toString(args));
            System.out.println("Gebruik: host poort type id [type id ...]   bv. 5000 SolarPanels pv1 WashingMachine wm1");
            return;
        }
        InetAddress host = InetAddress.getByName(args[0]);
        int poort = Integer.parseInt(args[1]);

        // Eigen broker starten: anders worden events nooit verwerkt
        EventBroker.getEventBroker().start();

        // Als client verbinden met de eventbroker van de server
        Network network = new Network();
        try {
            network.connect(host, poort);
        } catch (Exception e) {
            LogManager.error("Kan niet verbinden met " + host + ":" + poort + ". Draait de GUI en ben je ingelogd?");
            EventBroker.getEventBroker().stop();
            return;
        }
        LogManager.log("Verbonden met SmartMeter op " + host + ":" + poort);

        // Toestellen maken en starten (pas NA connect, anders gaan de eerste berichten verloren)
        List<Device> devices = new ArrayList<>();
        for (int i = 2; i + 1 < args.length; i += 2) {
            String type = args[i];
            String id = args[i + 1];
            Device device = switch (type) {
                case "SolarPanels" -> new SolarPanels(id);
                case "WashingMachine" -> new WashingMachine(id);
                case "WindTurbine" -> new WindTurbine(id);
                case "RobotVacuum" -> new RobotVacuum(id);
                default -> throw new IllegalArgumentException("Onbekend type " + type);
            };
            device.startDevice();
            devices.add(device);
            LogManager.log("Gestart: " + type + " " + id);
        }
        // 4. Wachten: de toestel-threads zijn daemon → zonder dit stopt de JVM meteen
        System.out.println("Druk op Enter om te stoppen...");
        new Scanner(System.in).nextLine();

        // 5. Netjes afsluiten
        for (Device device : devices) {
            device.terminate();
            LogManager.log("Gestopt: " + device.getId());
        }
        network.terminate();
        EventBroker.getEventBroker().stop();
        LogManager.log("Toestellen gestopt.");
    }
}
