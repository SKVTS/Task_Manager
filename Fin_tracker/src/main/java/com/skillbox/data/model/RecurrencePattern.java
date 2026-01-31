package com.skillbox.data.model;

public enum RecurrencePattern {
    HOURLY, DAILY, WEEKLY, BIWEEKLY, MONTHLY, YEARLY;

    public static RecurrencePattern fromString(String s) {
        if (s == null) return null;
        return switch (s.toLowerCase().trim()) {
            case "hourly" -> HOURLY;
            case "daily" -> DAILY;
            case "weekly" -> WEEKLY;
            case "biweekly" -> BIWEEKLY;
            case "monthly" -> MONTHLY;
            case "yearly" -> YEARLY;
            default -> null;
        };
    }
}
