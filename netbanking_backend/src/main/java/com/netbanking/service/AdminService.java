package com.netbanking.service;

import com.netbanking.dao.AccountDAO;
import com.netbanking.dao.TransactionDAO;
import com.netbanking.model.Account;
import com.netbanking.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.UUID;

public class AdminService {

    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    public void creditAccountByAdmin(
            long accountId,
            double amount,
            String remarks
    ) throws Exception {

        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false); // 🔒 TX START

            String refId = "AC-" + UUID.randomUUID()
                    .toString().substring(0, 8);
            Account account = accountDAO.getAccountForUpdate(conn, accountId);

            BigDecimal currentBalance = account.getBalance();
            BigDecimal newBalance = BigDecimal.valueOf(amount).add(currentBalance);

            transactionDAO.createTransaction(
                    conn,
                    accountId,
                    "ADD_FUNDS",
                    amount,
                    newBalance.doubleValue(),
                    "Admin Credit",
                    refId
            );

            accountDAO.updateBalance(
                    conn,
                    accountId,
                    newBalance.doubleValue()
            );

            conn.commit();
        }
    }

    public List<Account> getAllAccountsForAdmin(
            String search,
            String status,
            String accountType,
            int page,
            int size
    ) throws Exception {

        return accountDAO.getAllAccounts(
                search,
                status,
                accountType,
                page,
                size
        );
    }


    public void changeAccountStatus(
            long accountId,
            String status
    ) throws Exception {

        if (!List.of("ACTIVE", "FROZEN", "CLOSED").contains(status)) {
            throw new IllegalArgumentException("Invalid status");
        }

        try (Connection conn = DBUtil.getConnection()) {
            accountDAO.updateAccountStatus(conn, accountId, status);
        }
    }

}
