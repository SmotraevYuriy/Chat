package chat;

import java.io.*;
import java.net.InetAddress;
import java.net.Socket;

public class ClientHandler extends Thread {

    private final Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    private String username;
    private InetAddress clientAddress;
    private int fileReceivePort;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public InetAddress getClientAddress() {
        return clientAddress;
    }

    public int getFileReceivePort() {
        return fileReceivePort;
    }

    public String getUsername() {
        return username;
    }

    public void send(String msg) {
        out.println(msg);
        out.flush();
    }

    @Override
    public void run() {
        try (Socket s = socket) {

            clientAddress = socket.getInetAddress();

            in = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), "UTF-8"), true);

            out.println("Enter your username:");
            username = in.readLine();
            out.println("Hello, " + username + ". Welcome to chat.");
            out.println("You can type message or add a file.");
            out.println("To add a file type: /file YourFilePath");
            out.println("To exit type: /exit");

            fileReceivePort = Integer.parseInt(in.readLine());

            ChatServer.addClient(this);
            ChatServer.sendHistory(out);
            ChatServer.broadcast("SYSTEM", username + " joined the chat");

            String line;
            while ((line = in.readLine()) != null) {
                if (line.equalsIgnoreCase("/exit")) break;
                if (!line.isBlank()) ChatServer.broadcast(username, line);
            }

        } catch (IOException ignored) {
        } finally {
            ChatServer.removeClient(this);
            ChatServer.broadcast("SYSTEM", username + " left the chat");
        }
    }
}
