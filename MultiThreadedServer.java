import java.io.*;
import java.net.*;
import java.nio.file.*;

public class MultiThreadedServer {
    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(8082)) {
            System.out.println("MultiThreadedServer started on port 8082");
            while (true) {
                try {
                    Socket socket = serverSocket.accept();
                    new Thread(() -> handleRequest(socket)).start();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    static void handleRequest(Socket socket) {
        try (socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            String request = in.readLine();
            if ("READ".equals(request)) {
                String content = Files.readString(Paths.get("data.txt"));
                out.println(content);
            } else if ("STOP".equals(request)) {
                out.println("STOPPING");
                System.exit(0);
            }
        } catch (IOException e) {
            // Handle exception
        }
    }
}
