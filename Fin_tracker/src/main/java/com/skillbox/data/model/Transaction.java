package com.skillbox.data.model;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class Transaction {

    private long accountId;
    private long transactionId;
    private LocalDateTime dateTime;
    private String category;
    private BigDecimal amount;
    private TransactionType type;


    private BigDecimal taxRate;      // для Taxable
    private BigDecimal fxRate;       // для ForeignCurrency
    private RecurrencePattern recurrencePattern; // для Recurrent
    private Integer recurrenceCount; // для Recurrent
    private List<String> comments = new ArrayList<>(); // для Commentable
    private String rawExtras; // оригинальная строка extras при парсинге

    public Transaction() {}

    public Transaction(long accountId, long transactionId, LocalDateTime dateTime, String category, BigDecimal amount, String typeStr, String extras) {
        this.accountId = accountId;
        this.transactionId = transactionId;
        this.dateTime = dateTime;
        this.category = category;
        this.amount = amount;
        this.type = TransactionType.fromString(typeStr);
        this.rawExtras = extras;

        if (this.type == TransactionType.TAXABLE && extras != null && !extras.isBlank()) {
            try { this.taxRate = new BigDecimal(extras.trim()); } catch (Exception ignored) {}
        } else if (this.type == TransactionType.FOREIGN_CURRENCY && extras != null && !extras.isBlank()) {
            try { this.fxRate = new BigDecimal(extras.trim()); } catch (Exception ignored) {}
        } else if (this.type == TransactionType.RECURRENT && extras != null && !extras.isBlank()) {
            String[] parts = extras.split(";");
            if (parts.length >= 1) this.recurrencePattern = RecurrencePattern.fromString(parts[0].trim());
            if (parts.length >= 2) {
                try { this.recurrenceCount = Integer.parseInt(parts[1].trim()); } catch (Exception ignored) {}
            }
        } else if (this.type == TransactionType.COMMENTABLE && extras != null && !extras.isBlank()) {
            String[] parts = extras.split(";");
            for (String c : parts) if (!c.isBlank()) comments.add(c.trim());
        }
    }


    public long getAccountId() { return accountId; }
    public void setAccountId(long accountId) { this.accountId = accountId; }

    public long getTransactionId() { return transactionId; }
    public void setTransactionId(long transactionId) { this.transactionId = transactionId; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public BigDecimal getTaxRate() { return taxRate; }
    public void setTaxRate(BigDecimal taxRate) { this.taxRate = taxRate; }

    public BigDecimal getFxRate() { return fxRate; }
    public void setFxRate(BigDecimal fxRate) { this.fxRate = fxRate; }

    public RecurrencePattern getRecurrencePattern() { return recurrencePattern; }
    public void setRecurrencePattern(RecurrencePattern recurrencePattern) { this.recurrencePattern = recurrencePattern; }

    public Integer getRecurrenceCount() { return recurrenceCount; }
    public void setRecurrenceCount(Integer recurrenceCount) { this.recurrenceCount = recurrenceCount; }

    public List<String> getComments() { return comments; }
    public void setComments(List<String> comments) { this.comments = comments; }

    public String getRawExtras() { return rawExtras; }
    public void setRawExtras(String rawExtras) { this.rawExtras = rawExtras; }

    public BigDecimal getTaxRateOrNull() { return taxRate; }
    public BigDecimal getFxRateOrNull() { return fxRate; }

    public long getId() { return getTransactionId(); }
}
