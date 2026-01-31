package com.skillbox.data.model;


public class AccountInfo {
    private long accountId;
    private long userId;
    private AccountType type;

    public AccountInfo() {}

    public AccountInfo(long accountId, long userId, AccountType type) {
        this.accountId = accountId;
        this.userId = userId;
        this.type = type;
    }

    public long getAccountId() { return accountId; }
    public void setAccountId(long accountId) { this.accountId = accountId; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public AccountType getType() { return type; }
    public void setType(AccountType type) { this.type = type; }
}
