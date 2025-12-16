package ru.kurs.petrovkurs.controller;

import com.itextpdf.text.Document;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import ru.kurs.petrovkurs.model.MaintenanceSchedule;
import ru.kurs.petrovkurs.service.MaintenanceScheduleService;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class HelloController implements Initializable {
    private boolean notificationsViewed = false;
    private Font customFont;
    @FXML
    private VBox notificationPane;
    @FXML
    private ScrollPane notificationScroll;
    private MaintenanceScheduleService maintenanceScheduleService = new MaintenanceScheduleService();
    @FXML
    private StackPane contentStack;
    @FXML
    private Button btnMachines, btnActs, btnSchedule, btnTypes, btnClose;
    private String upcomingMaintenanceMessage;

    // Добавленные поля для счетчика
    @FXML
    private Label notificationCountLabel;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Menu calendarMenu = new Menu("Календарь");
        MenuItem calendarMenuItem = new MenuItem("Открыть календарь ТО");
        calendarMenuItem.setOnAction(e -> openCalendarWindow());
        calendarMenu.getItems().add(calendarMenuItem);
        try {
            // Укажите путь к вашему файлу шрифта
            String fontPath = getClass().getResource("/fonts/arial.ttf").toExternalForm();
            BaseFont baseFont = BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            customFont = new Font(baseFont, 12, Font.NORMAL);

        } catch (IOException | com.itextpdf.text.DocumentException e) {
            e.printStackTrace();
            // В случае ошибки можно оставить шрифт по умолчанию
            customFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);
        }

        // Инициализация счетчика уведомлений
        updateNotificationCount();

        prepareUpcomingMaintenanceMessage();

        PauseTransition delay = new PauseTransition(Duration.seconds(5));

        delay.setOnFinished(event -> {
            Platform.runLater(() -> notifyUpcomingMaintenance());
        });
        delay.play();
        handleMachines();

        detailsPane.setPrefWidth(300);

        // Обновляем счетчик каждые 30 секунд
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(30), e -> {
            updateNotificationCount();
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    // Метод для обновления счетчика уведомлений
    private void updateNotificationCount() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate dayAfterTomorrow = today.plusDays(2);

        List<LocalDate> targetDates = Arrays.asList(today, tomorrow, dayAfterTomorrow);

        List<MaintenanceSchedule> allSchedules = maintenanceScheduleService.findAll();

        long count = allSchedules.stream()
                .filter(ms -> ms.getNextDue() != null && targetDates.contains(ms.getNextDue()))
                .count();

        // Обновляем счетчик только если уведомления не просмотрены
        if (!notificationsViewed) {
            Platform.runLater(() -> {
                if (count > 0) {
                    notificationCountLabel.setText(String.valueOf(count));
                    notificationCountLabel.setVisible(true);
                } else {
                    notificationCountLabel.setVisible(false);
                }
            });
        }
    }

    // Метод для очистки счетчика
    private void clearNotificationCount() {
        Platform.runLater(() -> {
            notificationCountLabel.setText("0");
            notificationCountLabel.setVisible(false);
        });
    }

    private void prepareUpcomingMaintenanceMessage() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate dayAfterTomorrow = today.plusDays(2);

        List<LocalDate> targetDates = Arrays.asList(today, tomorrow, dayAfterTomorrow);

        List<MaintenanceSchedule> allSchedules = maintenanceScheduleService.findAll();

        // Группируем по дате следующего ТО
        Map<LocalDate, List<MaintenanceSchedule>> schedulesByDate = allSchedules.stream()
                .filter(ms -> ms.getNextDue() != null && targetDates.contains(ms.getNextDue()))
                .collect(Collectors.groupingBy(MaintenanceSchedule::getNextDue));

        // Обновляем счетчик только если уведомления не просмотрены
        long notificationCount = schedulesByDate.values().stream()
                .mapToLong(List::size)
                .sum();

        // Обновляем счетчик только если уведомления не просмотрены
        if (!notificationsViewed) {
            Platform.runLater(() -> {
                if (notificationCount > 0) {
                    notificationCountLabel.setText(String.valueOf(notificationCount));
                    notificationCountLabel.setVisible(true);
                } else {
                    notificationCountLabel.setVisible(false);
                }
            });
        }

        StringBuilder messageBuilder = new StringBuilder();




        // Обработка для каждого дня отдельно
        if (schedulesByDate.containsKey(today)) {
            messageBuilder.append("ТО на сегодня:\n");
            for (MaintenanceSchedule ms : schedulesByDate.get(today)) {
                messageBuilder.append("Модель: ").append(ms.getMachineModel().get()).append("\n");
                messageBuilder.append("Тип ТО: ").append(ms.getTypeNames()).append("\n");
                messageBuilder.append("Следующее ТО: ").append(ms.getNextDue().toString()).append("\n\n");
            }
            messageBuilder.append("\n");
        }

        if (schedulesByDate.containsKey(tomorrow)) {
            messageBuilder.append("ТО на завтра:\n");
            for (MaintenanceSchedule ms : schedulesByDate.get(tomorrow)) {
                messageBuilder.append("Модель: ").append(ms.getMachineModel().get()).append("\n");
                messageBuilder.append("Тип ТО: ").append(ms.getTypeNames()).append("\n");
                messageBuilder.append("Следующее ТО: ").append(ms.getNextDue().toString()).append("\n\n");
            }
            messageBuilder.append("\n");
        }

        if (schedulesByDate.containsKey(dayAfterTomorrow)) {
            messageBuilder.append("ТО на послезавтра:\n");
            for (MaintenanceSchedule ms : schedulesByDate.get(dayAfterTomorrow)) {
                messageBuilder.append("Модель: ").append(ms.getMachineModel().get()).append("\n");
                messageBuilder.append("Тип ТО: ").append(ms.getTypeNames()).append("\n");
                messageBuilder.append("Следующее ТО: ").append(ms.getNextDue().toString()).append("\n\n");
            }
        }

        if (messageBuilder.length() == 0) {
            upcomingMaintenanceMessage = "Нет запланированных ТО на сегодня, завтра или послезавтра.";
        } else {
            upcomingMaintenanceMessage = messageBuilder.toString();
        }
    }

    private void resetButtonStyles() {
        // Удаляем стиль у всех кнопок, чтобы только одна была выделена
        btnMachines.getStyleClass().remove("button-selected");
        btnActs.getStyleClass().remove("button-selected");
        btnSchedule.getStyleClass().remove("button-selected");
        btnTypes.getStyleClass().remove("button-selected");
        btnClose.getStyleClass().remove("button-selected");
    }

    @FXML
    private void handleMachines() {
        loadPane("/ru/kurs/petrovkurs/machines-table-view.fxml");
        resetButtonStyles();
        btnMachines.getStyleClass().add("button-selected");
    }

    @FXML
    private void handleActs() {
        loadPane("/ru/kurs/petrovkurs/maintenance-acts-table-view.fxml");
        resetButtonStyles();
        btnActs.getStyleClass().add("button-selected");
    }

    @FXML
    private void handleSchedule() {
        loadPane("/ru/kurs/petrovkurs/maintenance-schedule-table-view.fxml");
        resetButtonStyles();
        btnSchedule.getStyleClass().add("button-selected");
    }

    @FXML
    private void handleTypes() {
        loadPane("/ru/kurs/petrovkurs/maintenance-types-table-view.fxml");
        resetButtonStyles();
        btnTypes.getStyleClass().add("button-selected");
    }

    private void loadPane(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent pane = loader.load();
            contentStack.getChildren().setAll(pane);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void notifyUpcomingMaintenance() {
        // Если уведомления уже просмотрены, не показываем всплывающее окно и не обновляем счетчик
        if (notificationsViewed) {
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate dayAfterTomorrow = today.plusDays(2);

        // Создаём списки для каждого дня
        List<LocalDate> targetDates = Arrays.asList(today, tomorrow, dayAfterTomorrow);

        List<MaintenanceSchedule> allSchedules = maintenanceScheduleService.findAll();

        // Группируем по дате следующего ТО
        Map<LocalDate, List<MaintenanceSchedule>> schedulesByDate = allSchedules.stream()
                .filter(ms -> ms.getNextDue() != null && targetDates.contains(ms.getNextDue()))
                .collect(Collectors.groupingBy(MaintenanceSchedule::getNextDue));

        // Обновляем счетчик только если уведомления не просмотрены
        long notificationCount = schedulesByDate.values().stream()
                .mapToLong(List::size)
                .sum();

        Platform.runLater(() -> {
            if (notificationCount > 0) {
                notificationCountLabel.setText(String.valueOf(notificationCount));
                notificationCountLabel.setVisible(true);
            } else {
                notificationCountLabel.setVisible(false);
            }
        });

        StringBuilder message = new StringBuilder();

        // Обработка для каждого дня отдельно
        if (schedulesByDate.containsKey(today)) {
            message.append("ТО на сегодня:\n");
            for (MaintenanceSchedule ms : schedulesByDate.get(today)) {
                message.append("Модель: ").append(ms.getMachineModel().get()).append("\n");
                message.append("Тип ТО: ").append(ms.getTypeNames()).append("\n");
                message.append("Следующее ТО: ").append(ms.getNextDue().toString()).append("\n\n");
            }
            message.append("\n");
        }

        if (schedulesByDate.containsKey(tomorrow)) {
            message.append("ТО на завтра:\n");
            for (MaintenanceSchedule ms : schedulesByDate.get(tomorrow)) {
                message.append("Модель: ").append(ms.getMachineModel().get()).append("\n");
                message.append("Тип ТО: ").append(ms.getTypeNames()).append("\n");
                message.append("Следующее ТО: ").append(ms.getNextDue().toString()).append("\n\n");
            }
            message.append("\n");
        }

        if (schedulesByDate.containsKey(dayAfterTomorrow)) {
            message.append("ТО на послезавтра:\n");
            for (MaintenanceSchedule ms : schedulesByDate.get(dayAfterTomorrow)) {
                message.append("Модель: ").append(ms.getMachineModel().get()).append("\n");
                message.append("Тип ТО: ").append(ms.getTypeNames()).append("\n");
                message.append("Следующее ТО: ").append(ms.getNextDue().toString()).append("\n\n");
            }
        }

        if (message.length() == 0) {
            showNotification("Нет запланированных ТО на сегодня, завтра или послезавтра.");
        } else {
            showNotification(message.toString());
        }
    }

    private void showNotification(String message) {
        Stage notificationStage = new Stage();

        VBox root = new VBox();
        root.setStyle("-fx-background-color: #333333; -fx-padding: 10; -fx-background-radius: 5;");
        root.setOpacity(0.0);

        Label label = new Label(message);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 14;");
        label.setWrapText(true);

        ScrollPane scrollPane = new ScrollPane(label);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(100);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        root.getChildren().add(scrollPane);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);

        notificationStage.setScene(scene);
        notificationStage.setAlwaysOnTop(true);
        notificationStage.initStyle(StageStyle.UNDECORATED);

        Screen screen = Screen.getPrimary();
        Rectangle2D bounds = screen.getVisualBounds();

        double width = 300;
        double height = 150;

        notificationStage.setX(bounds.getMaxX() - width - 20);
        notificationStage.setY(bounds.getMaxY() - height - 20);
        notificationStage.setWidth(width);
        notificationStage.setHeight(height);

        notificationStage.show();

        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), root);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        PauseTransition delay = new PauseTransition(Duration.seconds(5));
        delay.setOnFinished(e -> {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(500), root);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(ev -> notificationStage.close());
            fadeOut.play();
        });
        delay.play();
    }

    @FXML
    private VBox detailsPane;
    @FXML
    private ScrollPane detailsScroll;

    @FXML
    private void toggleDetailsPane() {
        boolean isVisible = detailsPane.isVisible();

        if (isVisible) {
            // Если панель уже видима, закрываем её
            hideDetailsPane();
            handleMachines();
        } else {
            // Иначе показываем панель уведомлений
            showDetailsOnRightPane(upcomingMaintenanceMessage);
            detailsPane.setVisible(true);
            detailsPane.setManaged(true);
            resetButtonStyles();
            showDetailsPaneWithAnimation();

            // Очищаем счетчик при нажатии на кнопку
            clearNotificationCount();

            // Устанавливаем флаг, что уведомления просмотрены
            notificationsViewed = true;

            // Добавляем стиль к текущей кнопке
            btnClose.getStyleClass().add("button-selected");
        }
    }

    @FXML
    private void hideDetailsPane() {
        resetButtonStyles();
        hideDetailsPaneWithAnimation();
    }

    private void showDetailsOnRightPane(String message) {
        if (message == null || message.isEmpty()) {
            detailsPane.setVisible(false);
            detailsPane.setManaged(false);
            return;
        }
        detailsPane.setVisible(true);
        detailsPane.setManaged(true);
        Label label = new Label(message);
        label.setWrapText(true);
        label.setStyle("-fx-font-size: 14; -fx-text-fill: black;");
        VBox content = new VBox(label);
        content.setPadding(new Insets(10));
        content.setSpacing(10);
        detailsScroll.setContent(content);
    }

    private void showDetailsPaneWithAnimation() {
        detailsPane.setVisible(true);
        detailsPane.setManaged(true);
        double width = detailsPane.getWidth();
        detailsPane.setTranslateX(width);

        TranslateTransition transition = new TranslateTransition(Duration.millis(300), detailsPane);
        transition.setFromX(width);
        transition.setToX(0);
        transition.play();
    }

    private void hideDetailsPaneWithAnimation() {
        double width = detailsPane.getWidth();

        if (width == 0) {
            Platform.runLater(() -> hideDetailsPaneWithAnimation());
            return;
        }

        TranslateTransition transition = new TranslateTransition(Duration.millis(300), detailsPane);
        transition.setFromX(0);
        transition.setToX(width);
        transition.setOnFinished(e -> {
            detailsPane.setVisible(false);
            detailsPane.setManaged(false);
        });
        transition.play();
    }

    private void generatePdfOverdueReport() {
        List<MaintenanceSchedule> overdueList = maintenanceScheduleService.findAll().stream()
                .filter(ms -> ms.getNextDue() != null && ms.getNextDue().isBefore(LocalDate.now()))
                .collect(Collectors.toList());

        if (overdueList.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Отчет");
            alert.setHeaderText(null);
            alert.setContentText("Нет просроченных технических обслуживаний для отчета.");
            alert.showAndWait();
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Сохранить PDF отчет");
        FileNameExtensionFilter filter = new FileNameExtensionFilter("PDF файлы", "pdf");
        fileChooser.setFileFilter(filter);

        int userSelection = fileChooser.showSaveDialog(null);
        if (userSelection != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = fileChooser.getSelectedFile();
        String filePath = file.getAbsolutePath();
        if (!filePath.toLowerCase().endsWith(".pdf")) {
            filePath += ".pdf";
        }

        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();

            Font boldFont = new Font(customFont.getBaseFont(), 12);
            document.add(new Paragraph("Отчет: Просроченные ТО", boldFont));
            document.add(new Paragraph(" ", boldFont));

            float[] columnWidths = {150, 150, 150, 150};

            PdfPTable table = new PdfPTable(columnWidths);

            addTableHeader(table, "Модель");
            addTableHeader(table, "Тип ТО");
            addTableHeader(table, "Следующее ТО");
            addTableHeader(table, "Последнее ТО");

            for (MaintenanceSchedule ms : overdueList) {
                PdfPCell cell1 = new PdfPCell(new Phrase(ms.getMachineModel().get(), boldFont));
                cell1.setMinimumHeight(30);
                table.addCell(cell1);

                PdfPCell cell2 = new PdfPCell(new Phrase(ms.getTypeNames(), boldFont));
                cell2.setMinimumHeight(30);
                table.addCell(cell2);

                PdfPCell cell3 = new PdfPCell(new Phrase(ms.getNextDue().toString(), boldFont));
                cell3.setMinimumHeight(30);
                table.addCell(cell3);

                PdfPCell cell4 = new PdfPCell(new Phrase(ms.getLastDone().toString(), boldFont));
                cell4.setMinimumHeight(30);
                table.addCell(cell4);
            }

            document.add(table);
            document.close();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Отчет");
            alert.setHeaderText(null);
            alert.setContentText("PDF отчет успешно создан: " + filePath);
            alert.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText(null);
            alert.setContentText("Ошибка при создании PDF: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void addTableHeader(PdfPTable table, String headerTitle) {
        PdfPCell header = new PdfPCell();
        header.setMinimumHeight(30);
        header.setPhrase(new Paragraph(headerTitle, customFont));
        header.setBackgroundColor(new com.itextpdf.text.BaseColor(200, 200, 200));
        table.addCell(header);
    }

    @FXML
    private void btnPdfAction() {
        generatePdfOverdueReport();
    }
    @FXML
    private void openCalendarWindow() {
        try {
            Stage calendarStage = new Stage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/ru/kurs/petrovkurs/maintenance-calendar-view.fxml"));
            Scene scene = new Scene(loader.load());

            calendarStage.setTitle("Календарь технического обслуживания");
            calendarStage.setScene(scene);
            calendarStage.setWidth(900);
            calendarStage.setHeight(700);
            calendarStage.show();

        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Не удалось открыть календарь");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}