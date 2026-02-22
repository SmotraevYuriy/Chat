package chat;

import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {

    private static final int PORT = 8888;
    static final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private static final List<String> history = new CopyOnWriteArrayList<>();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        System.out.println("Chat server started on port " + PORT);

        FileServer fileServer = new FileServer(clients);
        fileServer.setDaemon(true);
        fileServer.start();

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket socket = serverSocket.accept();
                new ClientHandler(socket).start();
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    static void addClient(ClientHandler client) {
        clients.add(client);
    }

    static void removeClient(ClientHandler client) {
        clients.remove(client);
    }

    static void sendHistory(PrintWriter out) {
        for (String msg : history) out.println(msg);
        out.flush();
    }

    static void broadcast(String username, String text) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String full = "[" + timestamp + "] " + username + ": " + text;
        history.add(full);
        for (ClientHandler c : clients) c.send(full);
    }
}
