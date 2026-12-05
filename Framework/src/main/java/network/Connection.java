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
    private ReceiverThread receiverThread;

    public Connection(final InetAddress host, final int port) throws IOException {
        this.socket = new Socket(host, port);
        this.writer = new ObjectOutputStream(this.socket.getOutputStream());
        this.writer.flush();
        this.reader = new ObjectInputStream(this.socket.getInputStream());
    }

    public Connection(final Socket socket) throws IOException {
        this.socket = socket;
        this.writer = new ObjectOutputStream(socket.getOutputStream());
        this.writer.flush();
        this.reader = new ObjectInputStream(socket.getInputStream());
    }

    public void send(final Event e) throws IOException {
        this.writer.writeObject(e);
    }

    // Start ReceiverThread zodat main thread niet blokkeert
    public void receive(final Network network) {
        this.receiverThread = new ReceiverThread(network, this.reader);
        this.receiverThread.start();
    }

    public void close() {
        try {
            // Stop de receiverthread als er een gestart is
            if (null != receiverThread) this.receiverThread.terminate();
            this.socket.close();
        } catch (final IOException e) {
            throw new RuntimeException(e);
        }
    }
}

class ReceiverThread extends Thread {
    private final Network network;
    private final ObjectInputStream reader;
    private boolean running = true;

    protected ReceiverThread(final Network network, final ObjectInputStream reader) {
        this.network = network;
        this.reader = reader;
    }

    @Override
    public void run() {
        try {
            while (this.running) {
                Object e;
                e = this.reader.readObject();
                System.out.println(e);
                this.network.publishEvent((Event) e);
            }
        } catch (final IOException e) {
            System.out.println("Verbinding verbroken: "+e);
        } catch (final Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void terminate() {
        this.running = false;
    }
}
