package com.skillbox.controller.option;

public enum AggregateOption implements MenuOption {
    SUM("подсчёт суммы"),
    AVERAGE("подсчёт среднего значения"),
    COUNT("подсчёт количества");

    private final String description;

    AggregateOption(String description) { this.description = description; }

    public String getDescription() { return description; }

    // MenuOption methods
    @Override
    public int getOption() {
        return this.ordinal();
    }

    @Override
    public String getName() {
        return this.description;
    }

    public static AggregateOption fromInt(int i) {
        return switch (i) {
            case 0 -> SUM;
            case 1 -> AVERAGE;
            case 2 -> COUNT;
            default -> SUM;
        };
    }

    @Override
    public String toString() {
        return description;
    }
}
