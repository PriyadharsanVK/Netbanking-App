package com.netbanking.dao;

import com.netbanking.model.User;
import com.netbanking.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    public void createUser(String name, String email, String hashedPassword) throws Exception {

        String sql = """
            INSERT INTO users (name, email, password, role)
            VALUES (?, ?, ?, 'USER')
        """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hashedPassword);

            ps.executeUpdate();
        }
    }
    public User fetchByEmail(String email) throws Exception {

        String sql = """
        SELECT user_id, password, role
        FROM users
        WHERE email = ?
    """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getLong("user_id"));
                user.setPassword(rs.getString("password"));
                user.setRole(rs.getString("role"));
                return user;
            }
            return null;
        }
    }
}
