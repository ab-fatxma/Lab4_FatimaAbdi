package lab4;

 

import javafx.application.Application;

import javafx.scene.Scene;

import javafx.scene.control.Button;

import javafx.scene.layout.VBox;

import javafx.stage.Stage;

 

public class Main extends Application {

    @Override

    public void start(Stage stage) {

        stage.setTitle("Lab 4 - Main Menu");

 

        Button btnOpen = new Button("Open Student Details");

        btnOpen.setOnAction(e -> new StudentDetailWindow().show());

 

        VBox root = new VBox(15, btnOpen);

        stage.setScene(new Scene(root, 320, 140));

        stage.show();

    }

 

    public static void main(String[] args) { launch(args); }

}