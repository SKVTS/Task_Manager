package com.skillbox.data.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;


public class BalanceOperations {
    private long id;
    private long accountId;
    private LocalDateTime when;
    private BigDecimal amount;
    private String comment;

    public BalanceOperations() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getAccountId() { return accountId; }
    public void setAccountId(long accountId) { this.accountId = accountId; }

    public LocalDateTime getWhen() { return when; }
    public void setWhen(LocalDateTime when) { this.when = when; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
