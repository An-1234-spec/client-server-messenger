import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Server {

    private static ArrayList<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Server started...");

        while (true) {
            Socket socket = serverSocket.accept();
            System.out.println("Client connected!");

            ClientHandler handler = new ClientHandler(socket);
            clients.add(handler);

            new Thread(handler).start();
        }
    }

    static class ClientHandler implements Runnable {

        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;

        public ClientHandler(Socket socket) throws IOException {
            this.socket = socket;
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        }

        @Override
        public void run() {
            try {
                while (true) {
                    String msg = in.readLine();
                    if (msg == null) break;

                    System.out.println("Received: " + msg);

                    // Broadcast to all connected clients
                    for (ClientHandler ch : clients) {
                        ch.out.println(msg);
                    }
                }
            } catch (IOException e) {
                System.out.println("Client left.");
            }
        }
    }
}
