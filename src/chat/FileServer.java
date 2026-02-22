package chat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class FileServer extends Thread {

    private static final int FILE_PORT = 9999;
    private final List<ClientHandler> clients;

    public FileServer(List<ClientHandler> clients) {
        this.clients = clients;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(FILE_PORT)) {
            System.out.println("File server started on port " + FILE_PORT);

            while (true) {
                Socket socket = serverSocket.accept();
                new FileReceiver(socket, clients).start();
            }

        } catch (IOException e) {
            System.out.println("File server error: " + e.getMessage());
        }
    }
}
