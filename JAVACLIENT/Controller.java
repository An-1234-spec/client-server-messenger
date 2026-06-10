import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Controller {

    @FXML
    private TextArea chatArea;

    @FXML
    private TextField inputField;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public void initialize() {
        try {
            socket = new Socket("localhost", 5000);

            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        String finalMsg = msg;
                        Platform.runLater(() -> chatArea.appendText("Server: " + finalMsg + "\n"));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void send() {
        String msg = inputField.getText();

        if (msg == null || msg.isEmpty()) return;

        out.println(msg);
        chatArea.appendText("Client: " + msg + "\n");
        inputField.clear();
    }
}
