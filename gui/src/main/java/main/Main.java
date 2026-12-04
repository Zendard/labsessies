package main;

import gui.LoginWindow;
import gui.devices.WashingMachine;
import javafx.stage.Stage;

public class Main extends javafx.application.Application {
     //test voor loginwindow
    @Override
        public void start(Stage primaryStage) {
            var loginWindow = new LoginWindow(primaryStage);
            primaryStage.setTitle("Login window");
            primaryStage.setScene(loginWindow);
            primaryStage.show();
        }

        public static void main(String[] args) {
            var WM=new WashingMachine("WM-0");
            WM.startDevice();
            launch(args);
        }

    }
