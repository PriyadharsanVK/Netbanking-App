package com.netbanking.dto;

public class AddBeneficiaryRequest {

    private long fromAccountId;
    private long userId;
    private String beneficiaryAccountNumber;
    private String nickname;

    public AddBeneficiaryRequest() {}

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getFromAccountId() {
        return fromAccountId;
    }

    public void setFromAccountId(long fromAccountId) {
        this.fromAccountId = fromAccountId;
    }

    public String getBeneficiaryAccountNumber() {
        return beneficiaryAccountNumber;
    }
    public void setBeneficiaryAccountNumber(String beneficiaryAccountNumber) {
        this.beneficiaryAccountNumber = beneficiaryAccountNumber;
    }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
}

