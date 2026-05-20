import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server extends Application {

    private TextArea logArea;
    private Button startButton;
    private Label userCountLabel;

    // Thread-safe list to keep track of all connected Waiters (ClientHandlers)
    private CopyOnWriteArrayList<ClientHandler> handlers = new CopyOnWriteArrayList<>();
    private ServerSocket serverSocket;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // 1. Setup GUI
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setStyle("-fx-font-family: monospace; -fx-font-size: 13px;");

        startButton = new Button("Start Server");
        userCountLabel = new Label("Users online: 0");
        userCountLabel.setStyle("-fx-font-weight: bold;");

        HBox bottomBar = new HBox(20, startButton, userCountLabel);
        bottomBar.setPadding(new Insets(10));

        VBox layout = new VBox(5, logArea, bottomBar);
        layout.setPadding(new Insets(10));

        Scene scene = new Scene(layout, 450, 400);
        primaryStage.setTitle("Group Chat - Server");
        primaryStage.setX(0);
        primaryStage.setY(0);
        primaryStage.setScene(scene);
        primaryStage.show();


        primaryStage.setOnCloseRequest(e -> {
            if (serverSocket != null) try { serverSocket.close(); } catch (IOException ex) {log(ex.getMessage());}
        });

        startButton.setOnAction(e -> startServer());
    }

    private void startServer() {
        startButton.setDisable(true);

        // Background thread for network operations
        Thread serverThread = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(8000);
                log("Server started on port 8000. Waiting for users...");

                while (true) {
                    Socket socket = serverSocket.accept();
                    ClientHandler handler = new ClientHandler(socket);
                    handlers.add(handler);
                    new Thread(handler).start();
                }
            } catch (IOException e) {
                if (!serverSocket.isClosed()) log("Server Error: " + e.getMessage());
            }
        });
        serverThread.start();
    }

    // Helper to safely update the TextArea from background threads
    private void log(String msg) {
        Platform.runLater(() -> logArea.appendText(msg + "\n"));
    }


    private class ClientHandler implements Runnable {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
            } catch (IOException e) { log("Stream error."); }
        }

        @Override
        public void run() {
            try {
                // 1. HANDSHAKE: Wait for the "USER:Name" message
                String firstMsg = in.readLine();
                if (firstMsg != null && firstMsg.startsWith("USER:")) {
                    this.username = firstMsg.substring(5);
                    broadcast("SERVER: " + username + " has joined the chat!");
                    updateCount();
                } else {
                    socket.close();
                    return;
                }

                // 2. CHAT LOOP
                String message;
                while ((message = in.readLine()) != null) {
                    String formatted = username + ": " + message;
                    log(formatted);
                    broadcast(formatted);
                }
            } catch (IOException e) {
                // User disconnected
            } finally {
                handlers.remove(this);
                if (username != null) {
                    log(username + " left the room.");
                    broadcast("SERVER: " + username + " has left the chat.");
                    updateCount();
                }
                try { socket.close(); } catch (IOException e) {log(e.getMessage());}
            }
        }

        private void broadcast(String message) {
            for (ClientHandler h : handlers) {
                h.out.println(message);
            }
        }

        private void updateCount() {
            Platform.runLater(() -> userCountLabel.setText("Users online: " + handlers.size()));
        }
    }
}