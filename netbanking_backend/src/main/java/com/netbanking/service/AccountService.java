package com.netbanking.service;

import com.netbanking.dao.AccountDAO;
import com.netbanking.dao.TransactionDAO;
import com.netbanking.dto.TransactionStatementView;
import com.netbanking.model.Account;
import com.netbanking.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class AccountService {

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    /* =========================================================
       GET USER ACCOUNTS
       ========================================================= */
    public List<Account> getUserAccounts(long userId) throws Exception {
        return accountDAO.getAccountsByUserId(userId);
    }

    /* =========================================================
       CREATE ACCOUNT (USED BY ADMIN FLOW)
       ========================================================= */
    public void createAccountTransactional(
            Connection conn,
            long userId,
            String accountType
    ) throws Exception {

        String accountNumber = "ACC-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();

        String sql = """
            INSERT INTO accounts
            (account_number, account_type, balance, user_id, status)
            VALUES (?, ?, 0, ?, 'ACTIVE')
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, accountType);
            ps.setLong(3, userId);
            ps.executeUpdate();
        }
    }

    /* =========================================================
       TRANSFER TO BENEFICIARY
       ========================================================= */
    public void transferToBeneficiary(
            long fromAccountId,
            long toAccountId,
            BigDecimal amount
    ) throws Exception {

        Connection conn = null;

        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. Lock sender account
            Account sender = accountDAO.getAccountForUpdate(conn, fromAccountId);
            BigDecimal senderBalance = sender.getBalance();
            String senderAccountNumber = sender.getAccountNumber();

            if (senderBalance.compareTo(amount) < 0) {
                throw new IllegalStateException("Insufficient balance");
            }

            // 2. Lock receiver account
            Account receiver = accountDAO.getAccountForUpdate(conn, toAccountId);
            BigDecimal receiverBalance = receiver.getBalance();
            String receiverAccountNumber = receiver.getAccountNumber();

            String referenceId = generateReferenceId();

            // 3. Sender transaction (DEBIT)
            BigDecimal senderNewBalance = senderBalance.subtract(amount);

            transactionDAO.createTransaction(
                    conn,
                    fromAccountId,
                    "DEBIT",
                    amount.doubleValue(),
                    senderNewBalance.doubleValue(),
                    "Transfer to "+receiverAccountNumber,
                    referenceId
            );

            accountDAO.updateBalance(
                    conn,
                    fromAccountId,
                    senderNewBalance.doubleValue()
            );

            // 4. Receiver transaction (CREDIT)
            BigDecimal receiverNewBalance = receiverBalance.add(amount);

            transactionDAO.createTransaction(
                    conn,
                    toAccountId,
                    "CREDIT",
                    amount.doubleValue(),
                    receiverNewBalance.doubleValue(),
                    "Received from "+senderAccountNumber,
                    referenceId
            );

            accountDAO.updateBalance(
                    conn,
                    toAccountId,
                    receiverNewBalance.doubleValue()
            );

            conn.commit();

        } catch (Exception e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }

    /* =========================================================
       ACCOUNT STATEMENT
       ========================================================= */
    public List<TransactionStatementView> getStatement(
            long userId,
            long accountId,
            int page,
            int size,
            String sort,
            String order,
            String type,
            LocalDate from,
            LocalDate to
    ) throws Exception {

        // 🔒 Ensure account belongs to user
        if (!accountDAO.isAccountOwnedByUser(userId, accountId)) {
            throw new IllegalStateException("Unauthorized access");
        }

        return transactionDAO.getAccountTransactions(
                accountId,
                page,
                size,
                sort,
                order,
                type,
                from,
                to
        );
    }

    /* =========================================================
       UTIL
       ========================================================= */
    private String generateReferenceId() {
        return "TX-" + UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
    }

}
