package com.netbanking.dao;

import com.netbanking.model.Account;
import com.netbanking.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public List<Account> getAccountsByUserId(long userId) throws Exception {

        String sql = """
            SELECT user_id, account_id, account_number, account_type, balance
            FROM accounts
            WHERE user_id = ?
              AND status = 'ACTIVE'
        """;

        List<Account> accounts = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Account account = new Account();
                account.setUserID(rs.getLong("user_id"));
                account.setAccountId(rs.getLong("account_id"));
                account.setAccountNumber(rs.getString("account_number"));
                account.setAccountType(rs.getString("account_type"));
                account.setBalance(rs.getBigDecimal("balance"));

                accounts.add(account);
            }
        }
        return accounts;
    }

    public Account findByAccountNumber(
            Connection conn,
            String accountNumber
    ) throws Exception {

        String sql = """
        SELECT account_id, user_id
        FROM accounts
        WHERE account_number = ?
          AND status = 'ACTIVE'
    """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Account acc = new Account();
                acc.setAccountId(rs.getLong("account_id"));
                acc.setUserID(rs.getLong("user_id"));
                return acc;
            }
            return null;
        }
    }

    public boolean isAccountOwnedByUser(long userId, long accountId) throws Exception {
        String sql = """
        SELECT account_id, user_id
        FROM accounts
        WHERE account_id = ?
        AND user_id = ?
        """;
        try (Connection conn = DBUtil.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            ps.setLong(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return true;
            }
            return false;
        }
    }

    public void updateBalance(
            Connection conn,
            long accountId,
            double newBalance
    ) throws Exception {

        String sql = """
        UPDATE accounts
        SET balance = ?
        WHERE account_id = ?
    """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, newBalance);
            ps.setLong(2, accountId);
            ps.executeUpdate();
        }
    }

    public Account getAccountForUpdate(
            Connection conn,
            long accountId
    ) throws Exception {

        String sql = """
        SELECT account_id, account_number, account_type, balance
        FROM accounts
        WHERE account_id = ?
        FOR UPDATE
    """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                throw new IllegalStateException("Account not found");
            }

            Account account = new Account();
            account.setAccountId(rs.getLong("account_id"));
            account.setAccountNumber(rs.getString("account_number"));
            account.setAccountType(rs.getString("account_type"));
            account.setBalance(rs.getBigDecimal("balance"));

            return account;
        }
    }

    public List<Account> getAllAccounts(
            String search,
            String status,
            String accountType,
            int page,
            int size
    ) throws Exception {

        StringBuilder sql = new StringBuilder("""
        SELECT a.account_id, a.account_number, a.account_type,
               a.balance, a.status, u.email
        FROM accounts a
        JOIN users u ON a.user_id = u.user_id
        WHERE 1=1
    """);

        List<Object> params = new ArrayList<>();

        /* ---------- SEARCH ---------- */
        if (search != null && !search.isBlank()) {
            sql.append("""
            AND (
                LOWER(a.account_number) LIKE ?
                OR LOWER(u.email) LIKE ?
            )
        """);
            params.add("%" + search.toLowerCase() + "%");
            params.add("%" + search.toLowerCase() + "%");
        }

        /* ---------- STATUS ---------- */
        if (status != null && !status.isBlank()) {
            sql.append(" AND a.status = ?");
            params.add(status);
        }

        if (accountType != null && !accountType.isBlank()) {
            sql.append(" AND a.account_type = ?");
            params.add(accountType);
        }

        /* ---------- ORDER ---------- */
        sql.append(" ORDER BY a.account_id DESC ");

        /* ---------- PAGINATION ---------- */
        sql.append(" LIMIT ? OFFSET ?");
        params.add(size);
        params.add(page * size);

        List<Account> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Account acc = new Account();
                acc.setAccountId(rs.getLong("account_id"));
                acc.setAccountNumber(rs.getString("account_number"));
                acc.setAccountType(rs.getString("account_type"));
                acc.setBalance(rs.getBigDecimal("balance"));
                acc.setStatus(rs.getString("status"));
                acc.setEmail(rs.getString("email")); // admin needs this
                list.add(acc);
            }
        }

        return list;
    }


    public void updateAccountStatus(
            Connection conn,
            long accountId,
            String status
    ) throws Exception {

        String sql = """
        UPDATE accounts
        SET status = ?
        WHERE account_id = ?
    """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, accountId);
            ps.executeUpdate();
        }
    }

}
