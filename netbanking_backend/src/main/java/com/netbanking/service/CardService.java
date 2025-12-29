package com.netbanking.service;

import com.netbanking.dao.AccountDAO;
import com.netbanking.dao.CardDAO;
import com.netbanking.model.Card;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

public class CardService {

    private final CardDAO cardDAO = new CardDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    /* ================= USER ================= */

    public List<Card> getCardsForAccount(
            long accountId
    ) {

        return cardDAO.getCardsByAccount(accountId);
    }

    public void requestCard(
            long accountId,
            String cardType
    ) throws Exception {

//        if (!accountDAO.isAccountOwnedByUser(userId, accountId)) {
//            throw new IllegalStateException("Unauthorized account access");
//        }

        if (cardDAO.existsActiveOrRequestedCard(accountId, cardType)) {
            throw new IllegalStateException(
                    cardType + " card already exists or is pending approval"
            );
        }

        cardDAO.createCardRequest(accountId, cardType);
    }

    /* ================= ADMIN ================= */

    public List<Card> getPendingCardRequests() {
        return cardDAO.getPendingCardRequests();
    }

    public List<Card> getRejectedCardRequests() {
        return cardDAO.getRejectedCardRequests();
    }

    public void decideCardRequest(long cardId, boolean approve) {

        if (approve) {
            String cardNumber = generateCardNumber();
            LocalDate expiry = LocalDate.now().plusYears(5);

            cardDAO.approveCard(
                    cardId,
                    cardNumber,
                    Date.valueOf(expiry)
            );
        } else {
            cardDAO.rejectCard(cardId);
        }
    }

    /* ================= UTIL ================= */

    private String generateCardNumber() {

        Random r = new Random();
        StringBuilder sb = new StringBuilder("4"); // Visa-style

        for (int i = 0; i < 15; i++) {
            sb.append(r.nextInt(10));
        }
        return sb.toString();
    }
}
