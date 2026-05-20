import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class Client extends Application {

    private TextField usernameField;
    private Button connectButton;
    private TextArea chatArea;
    private TextField messageField;
    private Button sendButton;

    private PrintWriter out;
    private Socket socket;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {

        usernameField = new TextField();
        usernameField.setPromptText("Enter username...");
        usernameField.setPrefWidth(200);
        connectButton = new Button("Connect");

        HBox topBar = new HBox(10, usernameField, connectButton);
        topBar.setPadding(new Insets(10));


        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);


        messageField = new TextField();
        messageField.setPromptText("Type a message...");
        messageField.setDisable(true); // Locked until connected
        sendButton = new Button("Send");
        sendButton.setDisable(true);   // Locked until connected

        HBox bottomBar = new HBox(10, messageField, sendButton);
        bottomBar.setPadding(new Insets(10));

        // 4. Layout
        BorderPane layout = new BorderPane();
        layout.setTop(topBar);
        layout.setCenter(chatArea);
        layout.setBottom(bottomBar);

        Scene scene = new Scene(layout, 400, 350);
        primaryStage.setTitle("Group Chat Client");
        primaryStage.setX(200); // Slightly to the right so it doesn't hide the server
        primaryStage.setY(100);
        primaryStage.setScene(scene);
        primaryStage.show();

        // 5. Actions
        connectButton.setOnAction(e -> connectToServer());
        sendButton.setOnAction(e -> sendMessage());
        messageField.setOnAction(e -> sendMessage()); // Allow pressing Enter to send
    }

    private void connectToServer() {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) return; // Don't connect if name is empty


        usernameField.setDisable(true);
        connectButton.setDisable(true);

        // Background thread for network connection
        Thread connectThread = new Thread(() -> {
            try {
                socket = new Socket("localhost", 8000);
                out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));


                out.println("USER:" + username);

                // Unlock the chat controls
                Platform.runLater(() -> {
                    chatArea.appendText("Welcome to the group chat, " + username + "!\n\n");
                    messageField.setDisable(false);
                    sendButton.setDisable(false);
                    messageField.requestFocus();
                });

                // Listener Loop
                String serverMsg;
                while ((serverMsg = in.readLine()) != null) {
                    String finalMsg = serverMsg;
                    Platform.runLater(() -> chatArea.appendText(finalMsg + "\n"));
                }

            } catch (IOException e) {
                Platform.runLater(() -> {
                    chatArea.appendText("Error: Could not connect to server.\n");
                    usernameField.setDisable(false); // Let them try again
                    connectButton.setDisable(false);
                });
            }
        });
        connectThread.start();
    }

    private void sendMessage() {
        String text = messageField.getText().trim();
        if (!text.isEmpty() && out != null) {
            out.println(text); // Send raw text, server adds the username
            messageField.clear();
        }
    }
}