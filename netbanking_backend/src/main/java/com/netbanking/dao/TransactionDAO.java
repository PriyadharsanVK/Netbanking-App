package com.netbanking.dao;

import com.netbanking.dto.TransactionStatementView;
import com.netbanking.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    /* =========================================================
       CREATE TRANSACTION (CREDIT / DEBIT)
       ========================================================= */
    public void createTransaction(
            Connection conn,
            long accountId,
            String type,
            double amount,
            double balanceAfter,
            String description,
            String referenceId
    ) throws Exception {

        String sql = """
            INSERT INTO transactions
            (account_id, type, amount, balance_after, description, reference_id)
            VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.setDouble(4, balanceAfter);
            ps.setString(5, description);
            ps.setString(6, referenceId);
            ps.executeUpdate();
        }
    }

    /* =========================================================
       ACCOUNT STATEMENT (USER VIEW)
       ========================================================= */
    public List<TransactionStatementView> getAccountTransactions(
            long accountId,
            int page,
            int size,
            String sort,
            String order,
            String type,
            LocalDate from,
            LocalDate to
    ) throws Exception {

        StringBuilder sql = new StringBuilder("""
            SELECT
                type,
                amount,
                balance_after,
                description,
                reference_id,
                created_at
            FROM transactions
            WHERE account_id = ?
        """);

        List<Object> params = new ArrayList<>();
        params.add(accountId);

        if (type != null) {
            sql.append(" AND type = ?");
            params.add(type);
        }

        if (from != null) {
            sql.append(" AND created_at >= ?");
            params.add(from.atStartOfDay());
        }

        if (to != null) {
            sql.append(" AND created_at <= ?");
            params.add(to.atTime(23, 59, 59));
        }

        sql.append(" ORDER BY ")
                .append(sort != null ? sort : "created_at")
                .append(order != null && order.equalsIgnoreCase("asc")
                        ? " ASC" : " DESC");

        sql.append(" LIMIT ? OFFSET ?");
        params.add(size);
        params.add(page * size);

        List<TransactionStatementView> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps =
                     conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                TransactionStatementView v =
                        new TransactionStatementView();

                v.setType(rs.getString("type"));
                v.setAmount(rs.getBigDecimal("amount"));
                v.setBalanceAfter(rs.getBigDecimal("balance_after"));
                v.setDescription(rs.getString("description"));
                v.setReferenceId(rs.getString("reference_id"));
                v.setDate(
                        rs.getTimestamp("created_at")
                                .toLocalDateTime()
                );

                list.add(v);
            }
        }
        return list;
    }
}
