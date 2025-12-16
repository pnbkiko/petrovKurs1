package ru.kurs.petrovkurs;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import ru.kurs.petrovkurs.controller.WindowManager;
import ru.kurs.petrovkurs.util.Manager;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.geometry.Pos;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage primaryStage) {
        WindowManager.init(primaryStage);
        // Создаем окно загрузки
        Stage loadingStage = new Stage();
        VBox vbox = new VBox(new Label("Загрузка, пожалуйста подождите..."));
        vbox.setAlignment(Pos.CENTER);
        Scene loadingScene = new Scene(vbox, 300, 200);
        loadingStage.setScene(loadingScene);
        loadingStage.setTitle("Загрузка");
        loadingStage.show();

        // Выполняем загрузку в отдельном потоке
        new Thread(() -> {
            try {
                // Предварительная загрузка окон
                Platform.runLater(() -> {
                    try {
                        WindowManager.preloadWindow("machines", "/ru/kurs/petrovkurs/machines-table-view.fxml");
                        WindowManager.preloadWindow("maintenance_acts", "/ru/kurs/petrovkurs/maintenance-acts-table-view.fxml");
                        WindowManager.preloadWindow("maintenance_schedule", "/ru/kurs/petrovkurs/maintenance-schedule-table-view.fxml");
                        WindowManager.preloadWindow("maintenance_types", "/ru/kurs/petrovkurs/maintenance-types-table-view.fxml");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
                // Можно добавить дополнительные окна по необходимости

                // После загрузки переключиться на основное окно
                Platform.runLater(() -> {
                    try {
                        loadingStage.close(); // закрываем окно загрузки

                        // Инициализация основного окна
                        Manager.mainStage = primaryStage;
                        WindowManager.showPrimary();

                        // Убедитесь, что путь к FXML правильный и файл существует
                        String fxmlPath = "/ru/kurs/petrovkurs/hello-view.fxml";

                        // Загружаем основной интерфейс
                        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource(fxmlPath));
                        Scene scene = new Scene(fxmlLoader.load());

                        // Установка иконки
                        Image icon = new Image(getClass().getResource("/images/icon_main.png").toExternalForm());
                        primaryStage.getIcons().add(icon);
                        scene.getStylesheets().add(getClass().getResource("/ru/kurs/petrovkurs/styles.css").toExternalForm());
                        // Настройка окна
                        primaryStage.setTitle("Техническое обслуживание станков");
                        primaryStage.setScene(scene);
                        primaryStage.setWidth(1920);
                        primaryStage.setHeight(1080);

                        primaryStage.setMinWidth(1600);
                        primaryStage.setMinHeight(900);

                        primaryStage.show();

                    } catch (Exception e) {
                        e.printStackTrace(); // Вывод ошибок для диагностики
                    }
                });
            } catch (Exception e) {
                e.printStackTrace(); // Вывод ошибок для диагностики
            }
        }).start();
    }


    public static void main(String[] args) {
        launch();
    }
}