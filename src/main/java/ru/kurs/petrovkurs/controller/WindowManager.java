package ru.kurs.petrovkurs.controller;

import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class WindowManager {
    private static Stage primaryStage;
    private static Map<String, Scene> scenes = new HashMap<>();
    private static Map<String, Stage> stages = new HashMap<>();

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    public static void preloadWindow(String windowName, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(WindowManager.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            Stage stage = new Stage();
            stage.setScene(scene);
            stages.put(windowName, stage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void showWindow(String windowName) {
        Stage stage = stages.get(windowName);
        if (stage != null) {
            stage.show();
        }
    }

    public static void showPrimary() {
        primaryStage.show();
    }
}