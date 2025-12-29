package com.netbanking.dao;

import com.netbanking.dto.AccountApplicationRequest;
import com.netbanking.dto.AccountApplicationView;
import com.netbanking.model.AccountApplication;
import com.netbanking.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AccountApplicationDAO {
    public void createApplication(AccountApplicationRequest req) throws Exception {
        String sql = """
                INSERT INTO account_applications
                (user_id, full_name, phone, email, account_type)
                VALUES(?, ?, ?, ?, ?)
                """;

        try(Connection conn = DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setLong(1, req.getUserId());
            stmt.setString(2, req.getFullName());
            stmt.setString(3, req.getPhone());
            stmt.setString(4, req.getEmail());
            stmt.setString(5, req.getAccountType());
            stmt.executeUpdate();
        }
    }
    public List<AccountApplicationView> fetchApplications(
            String status,
            String search,
            String accountType,
            String order,
            int page,
            int size
    ) throws Exception {

        int offset = page * size;

        StringBuilder sql = new StringBuilder("""
        SELECT application_id, full_name, phone, email,
               account_type, status, applied_at
        FROM account_applications
        WHERE status = ?
    """);
        List<Object> params = new ArrayList<>();
        params.add(status);

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(full_name) LIKE ? OR LOWER(email) LIKE ?)");
            params.add("%" + search.toLowerCase() + "%");
            params.add("%" + search.toLowerCase() + "%");
        }

        if (accountType != null && !accountType.isBlank()) {
            sql.append(" AND account_type = ?");
            params.add(accountType);
        }

        sql.append(" ORDER BY applied_at ")
                .append("asc".equalsIgnoreCase(order) ? "ASC" : "DESC");

        sql.append(" LIMIT ? OFFSET ?");
        params.add(size);
        params.add(page * size);

        List<AccountApplicationView> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                AccountApplicationView view = new AccountApplicationView();
                view.setApplicationId(rs.getLong("application_id"));
                view.setFullName(rs.getString("full_name"));
                view.setPhone(rs.getString("phone"));
                view.setEmail(rs.getString("email"));
                view.setAccountType(rs.getString("account_type"));
                view.setStatus(rs.getString("status"));
                view.setAppliedAt(rs.getTimestamp("applied_at").toLocalDateTime());

                list.add(view);
            }
        }
        return list;
    }

    public AccountApplication fetchById(
            Connection conn,
            long applicationId
    ) throws Exception {

        String sql = """
        SELECT application_id, user_id, account_type, status
        FROM account_applications
        WHERE application_id = ?
    """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, applicationId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                AccountApplication app = new AccountApplication();
                app.setApplicationId(rs.getLong("application_id"));
                app.setUserId(rs.getLong("user_id"));
                app.setAccountType(rs.getString("account_type"));
                app.setStatus(rs.getString("status"));
                return app;
            }
            return null;
        }
    }

    public void updateStatus(
            Connection conn,
            long applicationId,
            String status
    ) throws Exception {

        String sql = """
        UPDATE account_applications
        SET status = ?, reviewed_at = CURRENT_TIMESTAMP
        WHERE application_id = ?
    """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, applicationId);
            ps.executeUpdate();
        }
    }

    public int countApplications(
            String status,
            String search,
            String accountType
    ) throws Exception {

        StringBuilder sql = new StringBuilder("""
        SELECT COUNT(*)
        FROM account_applications
        WHERE status = ?
    """);

        List<Object> params = new ArrayList<>();
        params.add(status);

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(full_name) LIKE ? OR LOWER(email) LIKE ?)");
            params.add("%" + search.toLowerCase() + "%");
            params.add("%" + search.toLowerCase() + "%");
        }

        if (accountType != null && !accountType.isBlank()) {
            sql.append(" AND account_type = ?");
            params.add(accountType);
        }

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }


}
