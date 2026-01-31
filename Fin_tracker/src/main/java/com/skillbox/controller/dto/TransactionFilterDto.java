package com.skillbox.controller.dto;

import com.skillbox.data.model.Account;
import com.skillbox.data.model.Transaction;
import com.skillbox.data.model.TransactionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public class TransactionFilterDto {

    private String category;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private String commentSubstring;

    public TransactionFilterDto() {}

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = (category == null || category.isBlank()) ? null : category; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getMinAmount() { return minAmount; }
    public void setMinAmount(BigDecimal minAmount) { this.minAmount = minAmount; }

    public BigDecimal getMaxAmount() { return maxAmount; }
    public void setMaxAmount(BigDecimal maxAmount) { this.maxAmount = maxAmount; }

    public String getCommentSubstring() { return commentSubstring; }
    public void setCommentSubstring(String commentSubstring) {
        this.commentSubstring = (commentSubstring == null || commentSubstring.isBlank()) ? null : commentSubstring.toLowerCase(Locale.ROOT);
    }


    public Predicate<Transaction> toPredicate(Function<Long, Optional<Account>> accountLookup) {
        return tx -> {
            try {
                if (category != null && !category.equals(tx.getCategory())) return false;

                if (startDate != null) {
                    if (tx.getDateTime() == null || tx.getDateTime().toLocalDate().isBefore(startDate)) return false;
                }
                if (endDate != null) {
                    if (tx.getDateTime() == null || tx.getDateTime().toLocalDate().isAfter(endDate)) return false;
                }

                BigDecimal value;
                TransactionType tt = tx.getType();
                if (tt == null) tt = TransactionType.REGULAR;

                switch (tt) {
                    case TAXABLE -> {
                        BigDecimal rate = tx.getTaxRate() == null ? BigDecimal.ZERO : tx.getTaxRate();
                        value = tx.getAmount().subtract(tx.getAmount().multiply(rate)).setScale(2, RoundingMode.HALF_UP);
                    }
                    case FOREIGN_CURRENCY -> {
                        BigDecimal fx = tx.getFxRate() == null ? BigDecimal.ONE : tx.getFxRate();
                        value = tx.getAmount().multiply(fx).setScale(2, RoundingMode.HALF_UP);
                    }
                    default -> value = tx.getAmount();
                }
                if (minAmount != null && value.compareTo(minAmount) < 0) return false;
                if (maxAmount != null && value.compareTo(maxAmount) > 0) return false;

                if (commentSubstring != null) {
                    if (tt != TransactionType.COMMENTABLE) return false;
                    List<String> comments = tx.getComments();
                    if (comments == null || comments.isEmpty()) return false;
                    boolean found = comments.stream()
                            .filter(s -> s != null)
                            .map(s -> s.toLowerCase(Locale.ROOT))
                            .anyMatch(s -> s.contains(commentSubstring));
                    if (!found) return false;
                }

                return true;
            } catch (Exception e) {

                return false;
            }
        };
    }

    public String describe() {
        StringBuilder sb = new StringBuilder();
        if (category != null) sb.append("категория — ").append(category).append(", ");
        if (startDate != null) sb.append("начальная дата — ").append(startDate).append(", ");
        if (endDate != null) sb.append("конечная дата — ").append(endDate).append(", ");
        if (minAmount != null) sb.append("минимальная сумма — ").append(minAmount).append(", ");
        if (maxAmount != null) sb.append("максимальная сумма — ").append(maxAmount).append(", ");
        if (commentSubstring != null) sb.append("комментарий содержит — ").append(commentSubstring).append(", ");
        String res = sb.toString().trim();
        if (res.endsWith(",")) res = res.substring(0, res.length() - 1).trim();
        return res;
    }
}
