package network;

import eventbroker.Event;
import eventbroker.EventBroker;
import eventbroker.EventListener;
import eventbroker.EventPublisher;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Network extends EventPublisher implements EventListener {
    // COW want wordt aangepast in conncetionListener in een andere thread
    private final List<Connection> connections = new CopyOnWriteArrayList<>();
    private ConnectionListener connectionListener;

    // Server
    public Network(int port) throws IOException {
        super();
        connectionListener = new ConnectionListener(this, port);
        EventBroker.getEventBroker().addEventListener(this);
        connectionListener.start();
    }

    // Client
    public Network() {
        super();
        EventBroker.getEventBroker().addEventListener(this);
    }

    public void connect(InetAddress host, int port) throws IOException {
        Socket socket = new Socket(host, port);
        this.connect(socket);
    }

    public void connect(Socket socket) throws IOException {
        Connection connection = new Connection(socket);
        connection.receive(this);
        connections.add(connection);
    }

    @Override
    public void handleEvent(Event e) {
        for (Connection connection : connections) {
            try {
                connection.send(e);
            } catch (IOException ex) {
                System.out.println("Een van de verbindingen is verbroken");
                connection.close();
                connections.remove(connection);
            }
        }
    }

    @Override
    public void terminate() {
        // Stop connectionListener als die er is
        if (connectionListener != null) {
            connectionListener.terminate();
        }
        // Sluit alle connections mooi af
        for (Connection connection : connections) {
            connection.close();
        }
    }
}
