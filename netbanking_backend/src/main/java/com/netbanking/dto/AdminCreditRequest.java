package com.netbanking.dto;

public class AdminCreditRequest {

    private long accountId;
    private double amount;
    private String remarks; // optional (cash / cheque)

    public AdminCreditRequest() {}

    public long getAccountId() {
        return accountId;
    }
    public void setAccountId(long accountId) {
        this.accountId = accountId;
    }

    public double getAmount() {
        return amount;
    }
    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getRemarks() {
        return remarks;
    }
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
