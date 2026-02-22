package chat;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {

    private static final String HOST = "localhost";
    private static final int PORT = 8888;
    private static final int FILE_PORT = 9999;
    private static final int FILE_RECEIVE_PORT = 9998;

    public static void main(String[] args) {

        new Thread(() -> {
            try (ServerSocket ss = new ServerSocket(FILE_RECEIVE_PORT)) {
                while (true) {
                    Socket s = ss.accept();
                    DataInputStream in = new DataInputStream(s.getInputStream());

                    String filename = in.readUTF();
                    long size = in.readLong();
                    byte[] data = in.readNBytes((int) size);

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
        }).start();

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
                } catch (IOException ignored) {
                }
            });
            reader.setDaemon(true);
            reader.start();

            String username = scanner.nextLine();
            out.println(username);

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
