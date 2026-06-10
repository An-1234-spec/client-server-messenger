import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.*;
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
        new Thread(() -> {
            try {
                socket = new Socket("localhost", 5000);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                String msg;
                while ((msg = in.readLine()) != null) {
                    String finalMsg = msg;
                    javafx.application.Platform.runLater(() ->
                            chatArea.appendText(finalMsg + "\n")
                    );
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    public void sendMessage() {
        String text = inputField.getText();
        if (!text.isEmpty()) {
            out.println("Client: " + text);
            inputField.clear();
        }
    }
}
