package lk.ijse.inp.inpexam;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Client extends Application {
    public static void main(String[] args) {
        launch(args);
    }
    @Override
    public void start(Stage stage) throws Exception {
        //.fxml file Loaded
        stage.setScene(new Scene(FXMLLoader.load(getClass().getResource("Clients.fxml"))));
        //Set Title
        stage.setTitle("Chat Room");
        //UI Loaded
        stage.show();

    }
}
