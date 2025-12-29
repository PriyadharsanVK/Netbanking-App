package com.netbanking.model;

import java.time.Instant;
import java.time.LocalDate;

public class Card {

    private long cardId;
    private long accountId;
    private String cardType;    // DEBIT / CREDIT
    private String cardNumber;  // full number (never send fully to UI)
    private String status;      // REQUESTED / ACTIVE / BLOCKED
    private Instant createdAt;
    private LocalDate expiryDate;

    public long getCardId() { return cardId; }
    public void setCardId(long cardId) { this.cardId = cardId; }

    public long getAccountId() { return accountId; }
    public void setAccountId(long accountId) { this.accountId = accountId; }

    public String getCardType() { return cardType; }
    public void setCardType(String cardType) { this.cardType = cardType; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

}
