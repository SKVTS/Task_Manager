package com.skillbox.controller.option;

import com.skillbox.data.model.Account;
import com.skillbox.data.model.Transaction;

import java.time.format.TextStyle;
import java.util.Locale;
import java.util.function.BiFunction;

public enum GroupOption implements MenuOption {
    NONE("без группировки"),
    MONTH("группировка по месяцам"),
    YEAR("группировка по годам"),
    DAY_OF_WEEK("группировка по дню недели"),
    CATEGORY("группировка по категории"),
    INCOME_EXPENSE("доход/расход"),
    ACCOUNT_TYPE("группировка по типу счёта"),
    USER_ID("группировка по ID пользователя");

    private final String description;

    GroupOption(String description) { this.description = description; }
    public String getDescription() { return description; }

    @Override
    public int getOption() {
        return this.ordinal();
    }

    @Override
    public String getName() {
        return this.description;
    }

    public BiFunction<Transaction, Account, String> grouper() {
        return switch (this) {
            case MONTH -> (tx, acc) -> {
                if (tx == null || tx.getDateTime() == null) return "UNKNOWN";
                return String.format("%04d-%02d", tx.getDateTime().getYear(), tx.getDateTime().getMonthValue());
            };
            case YEAR -> (tx, acc) -> {
                if (tx == null || tx.getDateTime() == null) return "UNKNOWN";
                return String.valueOf(tx.getDateTime().getYear());
            };
            case DAY_OF_WEEK -> (tx, acc) -> {
                if (tx == null || tx.getDateTime() == null) return "UNKNOWN";
                return tx.getDateTime().getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("ru"));
            };
            case CATEGORY -> (tx, acc) -> {
                if (tx == null) return "UNKNOWN";
                return tx.getCategory() == null ? "UNKNOWN" : tx.getCategory();
            };
            case INCOME_EXPENSE -> (tx, acc) -> {
                if (tx == null || tx.getAmount() == null) return "UNKNOWN";
                return tx.getAmount().signum() > 0 ? "Доход" : (tx.getAmount().signum() < 0 ? "Расход" : "Нулевой");
            };
            case ACCOUNT_TYPE -> (tx, acc) -> {
                if (acc == null) return "UNKNOWN";
                return String.valueOf(acc.getType());
            };
            case USER_ID -> (tx, acc) -> {
                if (acc == null) return "UNKNOWN";
                return String.valueOf(acc.getUserId());
            };
            case NONE -> (tx, acc) -> {
                if (tx == null) return "UNKNOWN";
                try {
                    return String.valueOf(tx.getTransactionId());
                } catch (Throwable t) {
                    try { return String.valueOf(tx.getId()); } catch (Throwable ex) { return "UNKNOWN"; }
                }
            };
            default -> (tx, acc) -> "UNKNOWN";
        };
    }

    public static GroupOption fromInt(int i) {
        return switch (i) {
            case 0 -> NONE; case 1 -> MONTH; case 2 -> YEAR; case 3 -> DAY_OF_WEEK;
            case 4 -> CATEGORY; case 5 -> INCOME_EXPENSE; case 6 -> ACCOUNT_TYPE; case 7 -> USER_ID;
            default -> NONE;
        };
    }

    @Override
    public String toString() {
        return description;
    }
}