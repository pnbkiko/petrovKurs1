package ru.kurs.petrovkurs.model;

import javafx.scene.paint.Color;
import java.time.LocalDate;

public class MaintenanceCalendarItem {
    private LocalDate date;
    private int overdueCount;
    private int todayCount;
    private int tomorrowCount;
    private int dayAfterTomorrowCount;
    private int futureCount;

    public MaintenanceCalendarItem(LocalDate date) {
        this.date = date;
    }

    // Геттеры и сеттеры
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public int getOverdueCount() { return overdueCount; }
    public void setOverdueCount(int overdueCount) { this.overdueCount = overdueCount; }

    public int getTodayCount() { return todayCount; }
    public void setTodayCount(int todayCount) { this.todayCount = todayCount; }

    public int getTomorrowCount() { return tomorrowCount; }
    public void setTomorrowCount(int tomorrowCount) { this.tomorrowCount = tomorrowCount; }

    public int getDayAfterTomorrowCount() { return dayAfterTomorrowCount; }
    public void setDayAfterTomorrowCount(int dayAfterTomorrowCount) { this.dayAfterTomorrowCount = dayAfterTomorrowCount; }

    public int getFutureCount() { return futureCount; }
    public void setFutureCount(int futureCount) { this.futureCount = futureCount; }

    public int getTotalCount() {
        return overdueCount + todayCount + tomorrowCount + dayAfterTomorrowCount + futureCount;
    }

    // Получить цвет для даты
    public String getColor() {
        LocalDate today = LocalDate.now();

        if (overdueCount > 0) {
            return "#ff4d4d"; // Красный для просроченных
        } else if (todayCount > 0) {
            return "#ffff66"; // Желтый для сегодня
        } else if (tomorrowCount > 0) {
            return "#66ffff"; // Голубой для завтра
        } else if (dayAfterTomorrowCount > 0) {
            return "#99ff99"; // Зеленый для послезавтра
        } else if (futureCount > 0) {
            return "#ccccff"; // Сиреневый для будущих
        } else {
            return "#f0f0f0"; // Серый для пустых
        }
    }

    // Получить всплывающую подсказку
    public String getTooltipText() {
        StringBuilder sb = new StringBuilder();
        sb.append(date.toString()).append("\n");

        if (getTotalCount() == 0) {
            sb.append("Нет запланированных ТО");
        } else {
            sb.append("Всего ТО: ").append(getTotalCount()).append("\n");
            if (overdueCount > 0) sb.append("Просроченные: ").append(overdueCount).append("\n");
            if (todayCount > 0) sb.append("Сегодня: ").append(todayCount).append("\n");
            if (tomorrowCount > 0) sb.append("Завтра: ").append(tomorrowCount).append("\n");
            if (dayAfterTomorrowCount > 0) sb.append("Послезавтра: ").append(dayAfterTomorrowCount).append("\n");
            if (futureCount > 0) sb.append("Будущие: ").append(futureCount);
        }

        return sb.toString();
    }
}