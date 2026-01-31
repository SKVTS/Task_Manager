package com.skillbox.data.model;

public enum AccountType {
    CURRENT(0),
    SAVINGS(1),
    CREDIT(2),
    UNKNOWN(-1);

    private final int code;

    AccountType(int code) { this.code = code; }

    public int getCode() { return code; }

    public static AccountType fromCode(int code) {
        return switch (code) {
            case 0 -> CURRENT;
            case 1 -> SAVINGS;
            case 2 -> CREDIT;
            default -> UNKNOWN;
        };
    }
}
