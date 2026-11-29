package com.example.weighttracker4000;

import java.time.LocalDate;

// A calorie total for one day or week, from WeightDatabase's SUM / GROUP BY queries
public class CalorieTotal {

    private final LocalDate startDate;   // the day, or the Sunday that starts the week
    private final int totalCalories;
    private final int entryCount;
    private final int daysLogged;        // number of different days with entries (always 1 for a daily total)

    public CalorieTotal(LocalDate startDate, int totalCalories, int entryCount, int daysLogged) {
        this.startDate = startDate;
        this.totalCalories = totalCalories;
        this.entryCount = entryCount;
        this.daysLogged = daysLogged;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public int getTotalCalories() {
        return totalCalories;
    }

    public int getEntryCount() {
        return entryCount;
    }

    public int getDaysLogged() {
        return daysLogged;
    }

    // Average calories per day that has entries, rounded to the nearest calorie
    public long getAveragePerDay() {
        return daysLogged == 0 ? 0 : Math.round((double) totalCalories / daysLogged);
    }
}
