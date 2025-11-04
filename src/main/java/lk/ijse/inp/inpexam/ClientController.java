package lk.ijse.inp.inpexam;

import javafx.application.Platform;
 
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.io.*;
import java.net.Socket;



public class ClientController {

    public ScrollPane chatScrollPane;
    public Button disConnectButton;
    @FXML private TextField usernameField, serverField, portField, messageField;
    @FXML private Button connectButton, sendButton;
    @FXML private VBox loginBox, chatBox, messageContainer;
    @FXML private ScrollPane chatScroll;


    //declaration
    private Socket socket;
    // use any type(int,double,String...) can convert, because use obj..super class - can read
    private ObjectInputStream in;
    //write
    private ObjectOutputStream out;
    private Thread listenerThread;
    private boolean running = false;
    private String username;



    @FXML
    public void initialize() {
        //first not showing chat box ,so set visible - false
        chatBox.setVisible(false);
        //clients adding new messages chatScroll bar can smoothly up-down
        messageContainer.heightProperty().addListener((obs, oldV, newV) -> chatScroll.setVvalue(1.0));
    }
//client add username and connected
    @FXML
    private void handleConnect() {
        try {
            //use trim it help to all text find(ex: sa   umya , trim get it correctly it not define spaces)
            username = usernameField.getText().trim();
            String host = serverField.getText().trim();
            int port = Integer.parseInt(portField.getText().trim());



            if (username.isEmpty()) {
                showAlert("Oops: Input Error", "Username empty");
                return;
            }

            //before declaration part now initializing
            socket = new Socket(host, port);
            // use write
            out = new ObjectOutputStream(socket.getOutputStream());
            //use read
            in = new ObjectInputStream(socket.getInputStream());

            out.writeObject(username);

            //clients add username and connected chat RooM
            //not showing loginBox - false
            loginBox.setVisible(false);
            //now clients can see chatBox
            chatBox.setVisible(true);

            appendTextMessage("Connected: " + username);

            running = true;
            listenerThread = new Thread(this::listenForMessages);
            listenerThread.setDaemon(true);
            listenerThread.start();

        } catch (Exception e) {
            showAlert("Connection Error", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSend() {
        String msg = messageField.getText().trim();
        if (!msg.isEmpty() && out != null) {
            try {
                out.writeObject(new Message(username, msg));
                // message send and messageField clear
                out.flush();
                messageField.clear();
            } catch (IOException e) {
                appendTextMessage("Oops...Error");
            }
        }
    }



    private void listenForMessages() {
        try {
            // use object class declare variable because it helps get any type messages
            Object obj;
            while (running && (obj = in.readObject()) != null) {

                if (obj instanceof Message msg) {
                    Platform.runLater(() -> {
                        if (msg.isText()) appendTextMessage(String.valueOf(msg));
                        else appendTextMessage(msg.getSender() + ": " + msg.getContent());
                    });
                }
            }
        } catch (Exception e) {
            if (running) Platform.runLater(() -> appendTextMessage(" Disconnected"));
        }
    }

    private void appendTextMessage(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        messageContainer.getChildren().add(label);
    }


//Alert
    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg);
        alert.setTitle(title);
        alert.showAndWait();
    }

    public void disconnect() {
        running = false;
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
