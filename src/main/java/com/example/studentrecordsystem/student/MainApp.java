package com.example.studentrecordsystem.student;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // TAMANG PATH - gamit ang / para sa folder separation
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/studentrecordsystem/main.fxml"));
             Scene scene = new Scene(loader.load(), 800, 550);

            primaryStage.setTitle("Student Management System");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}