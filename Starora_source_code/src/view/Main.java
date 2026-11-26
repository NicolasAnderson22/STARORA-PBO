package view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = ViewUtil.createFXMLLoader("login.fxml");
        Parent root = loader.load();
        Scene scene = new Scene(root, 960, 640);

        primaryStage.setTitle("Starora Rewards Management System - Login");
        primaryStage.setMinWidth(760);
        primaryStage.setMinHeight(560);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
