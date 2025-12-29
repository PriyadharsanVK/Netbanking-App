package com.netbanking.dao;

import com.netbanking.model.Card;
import com.netbanking.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CardDAO {

    /* ================= GET CARDS BY ACCOUNT ================= */

    public List<Card> getCardsByAccount(long accountId) {

        List<Card> cards = new ArrayList<>();

        String sql = """
            SELECT card_id,
                   account_id,
                   card_type,
                   card_number,
                   expiry_date,
                   status,
                   created_at
            FROM cards
            WHERE account_id = ?
            ORDER BY created_at DESC
        """;

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                cards.add(map(rs));
            }

        }
        catch (SQLException e) {
            throw new RuntimeException("Failed to fetch cards", e);
        }

        return cards;
    }

    /* ================= DUPLICATE CHECK ================= */

    public boolean existsActiveOrRequestedCard(
            long accountId,
            String cardType
    ) {

        String sql = """
            SELECT 1
            FROM cards
            WHERE account_id = ?
              AND card_type = ?
              AND status IN ('REQUESTED', 'ACTIVE')
            LIMIT 1
        """;

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountId);
            ps.setString(2, cardType);

            return ps.executeQuery().next();

        } catch (SQLException e) {
            throw new RuntimeException("Duplicate card check failed", e);
        }
    }

    /* ================= CREATE CARD REQUEST ================= */

    public void createCardRequest(
            long accountId,
            String cardType
    ) {

        String sql = """
            INSERT INTO cards
            (account_id, card_type, status)
            VALUES (?, ?, 'REQUESTED')
        """;

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, accountId);
            ps.setString(2, cardType);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to create card request", e);
        }
    }

    /* ================= ADMIN ================= */

    public List<Card> getPendingCardRequests() {

        List<Card> cards = new ArrayList<>();

        String sql = """
            SELECT *
            FROM cards
            WHERE status = 'REQUESTED'
            ORDER BY created_at ASC
        """;

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cards.add(map(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch pending card requests", e);
        }

        return cards;
    }

    public List<Card> getRejectedCardRequests() {
        List<Card> cards = new ArrayList<>();
        String sql = """
            SELECT *
            FROM cards
            WHERE status = 'REJECTED'
            ORDER BY created_at DESC
        """;
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cards.add(map(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch rejected card requests", e);
        }

        return cards;
    }

    public void approveCard(
            long cardId,
            String cardNumber,
            Date expiryDate
    ) {

        String sql = """
            UPDATE cards
            SET card_number = ?,
                expiry_date = ?,
                status = 'ACTIVE'
            WHERE card_id = ?
        """;

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cardNumber);
            ps.setDate(2, expiryDate);
            ps.setLong(3, cardId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to approve card", e);
        }
    }

    public void rejectCard(long cardId) {

        String sql = """
            UPDATE cards
            SET status = 'REJECTED'
            WHERE card_id = ?
        """;

        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, cardId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to reject card", e);
        }
    }

    /* ================= MAPPER ================= */

    private Card map(ResultSet rs) throws SQLException {

        Card c = new Card();
        c.setCardId(rs.getLong("card_id"));
        c.setAccountId(rs.getLong("account_id"));
        c.setCardType(rs.getString("card_type"));
        c.setCardNumber(rs.getString("card_number"));
        Date expirySqlDate = rs.getDate("expiry_date");
        if (expirySqlDate != null) {
            c.setExpiryDate(expirySqlDate.toLocalDate());
        } else {
            c.setExpiryDate(null);
        }
        c.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            c.setCreatedAt(ts.toInstant());
        }

        return c;
    }
}
