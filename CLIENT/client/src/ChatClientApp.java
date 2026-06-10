import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClientApp extends Application {

    private TextArea messagesArea;
    private TextField inputField;
    private Button sendButton;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private final String SERVER_HOST = "127.0.0.1"; // localhost
    private final int SERVER_PORT = 5000;

    @Override
    public void start(Stage primaryStage) {
        // UI Layout
        messagesArea = new TextArea();
        messagesArea.setEditable(false);

        inputField = new TextField();
        inputField.setPromptText("Type here...");

        sendButton = new Button("Send");

        sendButton.setOnAction(e -> sendMessage());
        inputField.setOnAction(e -> sendMessage()); // Enter key support

        HBox box = new HBox(10, inputField, sendButton);
        HBox.setHgrow(inputField, Priority.ALWAYS);

        VBox root = new VBox(10, messagesArea, box);
        VBox.setVgrow(messagesArea, Priority.ALWAYS);

        Scene scene = new Scene(root, 500, 400);

        primaryStage.setTitle("JavaFX Chat Client");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Connect to server
        connectToServer();
    }

    private void connectToServer() {
        new Thread(() -> {
            try {
                socket = new Socket(SERVER_HOST, SERVER_PORT);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                Platform.runLater(() ->
                        messagesArea.appendText("Connected to chat server.\n")
                );

                String msg;
                while ((msg = in.readLine()) != null) {
                    String finalMsg = msg;
                    Platform.runLater(() ->
                            messagesArea.appendText(finalMsg + "\n")
                    );
                }

            } catch (IOException e) {
                Platform.runLater(() ->
                        messagesArea.appendText("Cannot connect to server.\n")
                );
            }
        }).start();
    }

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;

        if (out != null) {
            out.println(text);
        } else {
            messagesArea.appendText("ERROR: Not connected to server.\n");
        }

        inputField.clear();
    }

    @Override
    public void stop() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }

    public static void main(String[] args) {
        launch(args);
    }
}
