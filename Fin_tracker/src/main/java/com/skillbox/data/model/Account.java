package com.skillbox.data.model;


public class Account {
    private long id;
    private AccountType type;
    private long userId;

    public Account() {}

    public Account(long id, int typeCode, long userId) {
        this.id = id;
        this.type = AccountType.fromCode(typeCode);
        this.userId = userId;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public AccountType getType() { return type; }
    public void setType(AccountType type) { this.type = type; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
}
