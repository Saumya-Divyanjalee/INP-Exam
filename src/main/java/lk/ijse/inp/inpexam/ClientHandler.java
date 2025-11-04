package lk.ijse.inp.inpexam;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;


//implements Runnable Interface
public class ClientHandler implements Runnable {
    //declaration
    private final Socket socket;
    private final List<ClientHandler> clients;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private String username;



    //Constructor
    public ClientHandler(Socket socket, List<ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
    }

    //implements runnable interface override run method -concurrency programming(Threads)
    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            username = (String) in.readObject();
            if (username == null || username.trim().isEmpty()) {
                username = "Anonymous_" + socket.getPort();
            }

            //use, multi thread safe
            synchronized (clients) {
                clients.add(this);
            }

            //call broadcast method
            broadcast(new Message("Server", " " + username + " joined the chat"));

            Object obj;
            while ((obj = in.readObject()) != null) {
                if (obj instanceof Message) {
                    Message msg = (Message) obj;
                    broadcast(msg);
                }
            }

        } catch (Exception e) {
            System.out.println("Connection lost: " + username);
        } finally {
            closeConnection();
        }
    }

// connected all clients showing ,sending messages
    private void broadcast(Message message) {
        synchronized (clients) {
            //use enhanced for loop easy way do it
            for (ClientHandler client : clients) {
                try {
                    client.out.writeObject(message);
                    client.out.flush();
                } catch (IOException ignored) {}
            }
        }
        System.out.println(message.getSender() + ": " + (message.isText() ? "[]" : message.getContent()));
    }

    private void closeConnection() {
        try {
            synchronized (clients) {
                clients.remove(this);
            }
            //client logout in chat Room , showing server that information
            broadcast(new Message("Server", " " + username + " left the chat"));

            if (in != null) in.close();
            if (out != null) out.close();
            if (!socket.isClosed()) socket.close();

        } catch (IOException ignored) {}
    }
}
