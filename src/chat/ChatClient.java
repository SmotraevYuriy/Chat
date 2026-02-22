package chat;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {

    private static final String HOST = "localhost";
    private static final int PORT = 8888;
    private static final int FILE_PORT = 9999;

    public static void main(String[] args) {

        int myFilePort;
        ServerSocket fileServerSocket;

        try {
            fileServerSocket = new ServerSocket(0);
            myFilePort = fileServerSocket.getLocalPort();
        } catch (IOException e) {
            System.out.println("Cannot open file receive port: " + e.getMessage());
            return;
        }

        try (Socket socket = new Socket(HOST, PORT)) {

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), "UTF-8"));
            PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

            Scanner scanner = new Scanner(System.in);

            Thread reader = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        System.out.println(line);
                    }
                } catch (IOException ignored) {}
            });
            reader.setDaemon(true);
            reader.start();

            String username = scanner.nextLine();
            out.println(username);

            out.println(myFilePort);

            Thread fileReceiverThread = new Thread(() -> {
                try {
                    while (true) {
                        Socket s = fileServerSocket.accept();
                        DataInputStream dis = new DataInputStream(s.getInputStream());

                        String filename = dis.readUTF();
                        long size = dis.readLong();
                        byte[] data = dis.readNBytes((int) size);

                        File dir = new File("downloads");
                        if (!dir.exists()) dir.mkdir();

                        FileOutputStream fos = new FileOutputStream(new File(dir, filename));
                        fos.write(data);
                        fos.close();

                        System.out.println("File saved: downloads/" + filename);
                    }
                } catch (IOException e) {
                    System.out.println("File receive error: " + e.getMessage());
                }
            });
            fileReceiverThread.setDaemon(true);
            fileReceiverThread.start();

            while (true) {
                String input = scanner.nextLine();

                if (input.startsWith("/file ")) {
                    sendFile(username, input.substring(6).trim());
                    continue;
                }

                out.println(input);
                if ("/exit".equalsIgnoreCase(input)) break;
            }

        } catch (IOException e) {
            System.out.println("Cannot connect to server: " + e.getMessage());
        }
    }

    private static void sendFile(String username, String path) {
        File file = new File(path);
        if (!file.exists()) {
            System.out.println("File not found: " + path);
            return;
        }

        try (Socket socket = new Socket(HOST, FILE_PORT);
             DataOutputStream out = new DataOutputStream(socket.getOutputStream());
             FileInputStream fis = new FileInputStream(file)) {

            byte[] data = fis.readAllBytes();

            out.writeUTF(username);
            out.writeUTF(file.getName());
            out.writeLong(data.length);
            out.write(data);
            out.flush();

            System.out.println("File sent: " + file.getName());

        } catch (IOException e) {
            System.out.println("File send error: " + e.getMessage());
        }
    }
}
