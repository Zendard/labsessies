package network;

import eventbroker.Event;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;

public class Connection {
    private final ObjectInputStream reader;
    private final ObjectOutputStream writer;
    private final Socket socket;

    public Connection(InetAddress host, int port) throws IOException {
        super();
        socket = new Socket(host, port);
        writer = new ObjectOutputStream(socket.getOutputStream());
        writer.flush();
        reader = new ObjectInputStream(socket.getInputStream());
    }

    public Connection(Socket socket) throws IOException {
        super();
        this.socket = socket;
        writer = new ObjectOutputStream(socket.getOutputStream());
        writer.flush();
        reader = new ObjectInputStream(socket.getInputStream());
    }

    public void send(Event e) throws IOException {
        System.out.println("bezig met sturen..");
        writer.writeObject(e);
    }

    public void receive(Network network) {
        ReceiverThread receiverThread = new ReceiverThread(network, reader);
        receiverThread.start();
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

class ReceiverThread extends Thread {
    private final Network network;
    private final ObjectInputStream reader;

    protected ReceiverThread(Network network, ObjectInputStream reader) {
        this.network = network;
        this.reader = reader;
    }

    @Override
    public void run() {
        try {
            while (true) {

                Event e = null;
                e = (Event) reader.readObject();

                network.publishEvent(e);
            }
        } catch (IOException e) {
            System.out.println("Verbinding verbroken.");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
