package network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

// Listens for incoming connections
public class ConnectionListener extends Thread {
    private final Network network;
    private final ServerSocket serverSocket;
    private volatile boolean flag = true;

    public ConnectionListener(Network network, int serverPort) throws IOException {
        super();
        this.network = network;
        this.serverSocket = new ServerSocket(serverPort);
    }

    @Override
    public void run() {
        while (flag) {
            try {
                Socket socket = serverSocket.accept();
                network.connect(socket);
            } catch (IOException _) {
            }
        }
    }

    public void terminate() {
        flag = false;
        try {
            serverSocket.close();
        } catch (IOException _) {
        }
    }
}
