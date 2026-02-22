package chat;

import java.io.*;
import java.net.Socket;
import java.util.List;

public class FileReceiver extends Thread {

    private final Socket socket;
    private final List<ClientHandler> clients;

    public FileReceiver(Socket socket, List<ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
    }

    @Override
    public void run() {
        try (Socket s = socket;
             DataInputStream in = new DataInputStream(s.getInputStream())) {

            String username = in.readUTF();
            String filename = in.readUTF();
            long size = in.readLong();
            byte[] data = in.readNBytes((int) size);

            for (ClientHandler c : clients) {
                if (!c.getUsername().equals(username)) {

                    try (Socket fs = new Socket(c.getClientAddress(), c.getFileReceivePort());
                         DataOutputStream dos = new DataOutputStream(fs.getOutputStream())) {

                        dos.writeUTF(filename);
                        dos.writeLong(data.length);
                        dos.write(data);
                        dos.flush();
                    }
                }
            }

            System.out.println("File received: " + filename + " from " + username);

        } catch (IOException e) {
            System.out.println("FileReceiver error: " + e.getMessage());
        }
    }
}
