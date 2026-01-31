package com.skillbox.data.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;


public class AccountStatement {
    private long id;
    private long accountId;
    private LocalDateTime dateTime;
    private BigDecimal amount;
    private String description;

    public AccountStatement() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getAccountId() { return accountId; }
    public void setAccountId(long accountId) { this.accountId = accountId; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
