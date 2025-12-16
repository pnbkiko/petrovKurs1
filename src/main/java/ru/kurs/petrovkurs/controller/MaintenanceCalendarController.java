package ru.kurs.petrovkurs.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import ru.kurs.petrovkurs.model.MaintenanceCalendarItem;
import ru.kurs.petrovkurs.model.MaintenanceSchedule;
import ru.kurs.petrovkurs.service.MaintenanceScheduleService;

import java.net.URL;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class MaintenanceCalendarController implements Initializable {

    @FXML
    private Label monthYearLabel;

    @FXML
    private GridPane calendarGrid;

    @FXML
    private Button prevMonthButton;

    @FXML
    private Button nextMonthButton;

    @FXML
    private Button closeButton;

    @FXML
    private VBox legendBox;

    private YearMonth currentYearMonth;
    private MaintenanceScheduleService maintenanceScheduleService = new MaintenanceScheduleService();
    private List<MaintenanceSchedule> allSchedules;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        currentYearMonth = YearMonth.now();
        allSchedules = maintenanceScheduleService.findAll();

        updateCalendar();
        createLegend();

        prevMonthButton.setOnAction(e -> {
            currentYearMonth = currentYearMonth.minusMonths(1);
            updateCalendar();
        });

        nextMonthButton.setOnAction(e -> {
            currentYearMonth = currentYearMonth.plusMonths(1);
            updateCalendar();
        });

        closeButton.setOnAction(e -> {
            Stage stage = (Stage) closeButton.getScene().getWindow();
            stage.close();
        });
    }

    private void updateCalendar() {
        // Обновляем заголовок
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("ru"));
        monthYearLabel.setText(currentYearMonth.format(formatter));

        // Очищаем grid
        calendarGrid.getChildren().clear();

        // Добавляем заголовки дней недели
        String[] dayNames = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"};
        for (int i = 0; i < 7; i++) {
            Label dayLabel = new Label(dayNames[i]);
            dayLabel.setAlignment(Pos.CENTER);
            dayLabel.setMaxWidth(Double.MAX_VALUE);
            dayLabel.setStyle("-fx-font-weight: bold; -fx-padding: 5;");
            calendarGrid.add(dayLabel, i, 0);
        }

        // Получаем первый день месяца
        LocalDate firstOfMonth = currentYearMonth.atDay(1);
        // Определяем день недели для первого дня (1 = понедельник, 7 = воскресенье)
        int dayOfWeek = firstOfMonth.getDayOfWeek().getValue(); // Уже 1-7

        // Заполняем календарь
        int row = 1;
        int col = dayOfWeek - 1; // Индексы с 0

        for (int day = 1; day <= currentYearMonth.lengthOfMonth(); day++) {
            LocalDate currentDate = currentYearMonth.atDay(day);

            // Создаем ячейку календаря
            VBox dayCell = new VBox(2);
            dayCell.setAlignment(Pos.TOP_CENTER);
            dayCell.setMinSize(60, 60);
            dayCell.setMaxSize(60, 60);

            // Номер дня
            Label dayNumber = new Label(String.valueOf(day));
            dayNumber.setFont(Font.font("System", FontWeight.BOLD, 14));

            // Получаем данные для этой даты
            MaintenanceCalendarItem calendarItem = getCalendarItemForDate(currentDate);

            // Устанавливаем цвет фона
            dayCell.setStyle("-fx-background-color: " + calendarItem.getColor() +
                    "; -fx-border-color: #cccccc; -fx-border-width: 1;");

            // Добавляем счетчик ТО
            int totalCount = calendarItem.getTotalCount();
            if (totalCount > 0) {
                Label countLabel = new Label(String.valueOf(totalCount));
                countLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #333333;");
                dayCell.getChildren().addAll(dayNumber, countLabel);
            } else {
                dayCell.getChildren().add(dayNumber);
            }

            // Добавляем всплывающую подсказку
            Tooltip tooltip = new Tooltip(calendarItem.getTooltipText());
            Tooltip.install(dayCell, tooltip);

            // Размещаем в grid
            calendarGrid.add(dayCell, col, row);

            // Переходим к следующему дню
            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
        }
    }

    private MaintenanceCalendarItem getCalendarItemForDate(LocalDate date) {
        MaintenanceCalendarItem item = new MaintenanceCalendarItem(date);

        // Фильтруем ТО для этой даты
        List<MaintenanceSchedule> schedulesForDate = allSchedules.stream()
                .filter(ms -> ms.getNextDue() != null && ms.getNextDue().equals(date))
                .collect(Collectors.toList());

        if (!schedulesForDate.isEmpty()) {
            LocalDate today = LocalDate.now();

            // Разделяем по категориям
            for (MaintenanceSchedule schedule : schedulesForDate) {
                LocalDate nextDue = schedule.getNextDue();

                if (nextDue.isBefore(today)) {
                    item.setOverdueCount(item.getOverdueCount() + 1);
                } else if (nextDue.equals(today)) {
                    item.setTodayCount(item.getTodayCount() + 1);
                } else if (nextDue.equals(today.plusDays(1))) {
                    item.setTomorrowCount(item.getTomorrowCount() + 1);
                } else if (nextDue.equals(today.plusDays(2))) {
                    item.setDayAfterTomorrowCount(item.getDayAfterTomorrowCount() + 1);
                } else {
                    item.setFutureCount(item.getFutureCount() + 1);
                }
            }
        }

        return item;
    }

    private void createLegend() {
        legendBox.getChildren().clear();

        // Заголовок легенды
        Label legendTitle = new Label("Легенда:");
        legendTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        legendBox.getChildren().add(legendTitle);

        // Элементы легенды
        String[][] legendItems = {
                {"#ff4d4d", "Просроченные ТО"},
                {"#ffff66", "ТО на сегодня"},
                {"#66ffff", "ТО на завтра"},
                {"#99ff99", "ТО на послезавтра"},
                {"#ccccff", "Будущие ТО"},
                {"#f0f0f0", "Нет ТО"}
        };

        for (String[] item : legendItems) {
            HBox legendItem = new HBox(10);
            legendItem.setAlignment(Pos.CENTER_LEFT);

            // Цветной квадрат
            Label colorBox = new Label();
            colorBox.setMinSize(20, 20);
            colorBox.setMaxSize(20, 20);
            colorBox.setStyle("-fx-background-color: " + item[0] + "; -fx-border-color: #999999; -fx-border-width: 1;");

            // Описание
            Label description = new Label(item[1]);

            legendItem.getChildren().addAll(colorBox, description);
            legendBox.getChildren().add(legendItem);
        }
    }
}