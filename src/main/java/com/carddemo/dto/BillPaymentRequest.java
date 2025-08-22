package com.carddemo.dto;

public class BillPaymentRequest {
    private String accountId;
    private boolean confirmed;

    // Constructors
    public BillPaymentRequest() {}

    // Getters and Setters
    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }

    public boolean isConfirmed() { return confirmed; }
    public void setConfirmed(boolean confirmed) { this.confirmed = confirmed; }
}