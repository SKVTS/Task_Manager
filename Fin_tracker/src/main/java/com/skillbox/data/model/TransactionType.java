package com.skillbox.data.model;

public enum TransactionType {
    REGULAR,
    TAXABLE,
    RECURRENT,
    FOREIGN_CURRENCY,
    COMMENTABLE;

    public static TransactionType fromString(String s) {
        if (s == null) return REGULAR;
        return switch (s.toLowerCase().trim()) {
            case "regular" -> REGULAR;
            case "taxable" -> TAXABLE;
            case "recurrent" -> RECURRENT;
            case "foreigncurrency", "foreign_currency", "foreign" -> FOREIGN_CURRENCY;
            case "commentable" -> COMMENTABLE;
            default -> REGULAR;
        };
    }
}
