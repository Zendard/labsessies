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
    private final List<Connection> connections = new CopyOnWriteArrayList<>();
    /*gewone array niet threadsfe, geeft problemen bij hetoverlopen, als iemand een listener toevoegd en we ondertussen bezig
    zijn met handleEvent hebben we nietideaal gedrag, gebruik van CopyOnWriteArrayList vehinderd dat
    -> waarom niet synchronized? dit zou minder resources vragen... */
    private ConnectionListener connectionListener = null;

    // Server
    public Network(int port) throws IOException {
        super();
        connectionListener = new ConnectionListener(this, port);
        EventBroker.getEventBroker().addEventListener(this);
        connectionListener.start();
    }

    // Client
    public Network() throws IOException {
        super();
        EventBroker.getEventBroker().addEventListener(this);
    }

    public void connect(InetAddress host, int port) {
        try {
            Socket socket = new Socket(host, port);
            Connection connection = new Connection(socket);
            connection.receive(this);
            connections.add(connection);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    public void connect(Socket socket) {
        try {
            Connection connection = new Connection(socket);
            connection.receive(this);
            connections.add(connection);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void handleEvent(Event e) {
        for (Connection connection : connections) {
            try {
                connection.send(e);
            } catch (IOException ex) {
                System.out.println("een verbinding is weg...");
                connection.close();
                connections.remove(connection);
            }
        }
    }

    @Override
    public void terminate() {
        if (connectionListener != null) {
            connectionListener.terminate();
        }
        for (Connection connection : connections) {
            connection.close();
        }
    }
}
