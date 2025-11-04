package lk.ijse.inp.inpexam;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Server {
    //port number not changed (because use final key word)
    private static final int PORT = 5000;
    //handle multiple clients , so use List and ArrayList, using - .synchronizedList it helps multiple thread safe and avoid race condition,it helps less errors,programme smooth
    private static final List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());


    public static void main(String[] args) {
        System.out.println("Server Started ");

        //server start
        //use try-catch - programme not crash
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            //use loop
            while (true) {
                //accepted client login - Chat RooM
                Socket socket = serverSocket.accept();
                System.out.println("New client connected Chat RooM: " + socket.getInetAddress());


                //creat object for ClientHandler class and pass arguments
                //use ClientHandler class because it helps clean and readable code
                ClientHandler clientHandler = new ClientHandler(socket, clients);
                new Thread((Runnable) clientHandler).start();
            }


        } catch (IOException e) {
            //not work - error
            System.out.println("Server Error ");
        }
    }
}
