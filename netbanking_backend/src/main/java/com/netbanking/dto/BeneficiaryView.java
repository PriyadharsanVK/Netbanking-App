package com.netbanking.dto;

import java.time.LocalDateTime;

public class BeneficiaryView {

    private long beneficiaryId;
    private String beneficiaryAccountNumber;
    private String nickname;
    private LocalDateTime createdAt;

    public BeneficiaryView() {}

    public long getBeneficiaryId() {
        return beneficiaryId;
    }
    public void setBeneficiaryId(long beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public String getBeneficiaryAccountNumber() {
        return beneficiaryAccountNumber;
    }
    public void setBeneficiaryAccountNumber(String beneficiaryAccountNumber) {
        this.beneficiaryAccountNumber = beneficiaryAccountNumber;
    }

    public String getNickname() {
        return nickname;
    }
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
