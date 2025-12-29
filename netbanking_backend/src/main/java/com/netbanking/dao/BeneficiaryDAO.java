package com.netbanking.dao;



import com.netbanking.dto.BeneficiaryView;
import com.netbanking.model.Beneficiary;
import com.netbanking.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BeneficiaryDAO {
    public void addBeneficiary(
            Connection conn,
            long fromAccountId,
            long userId,
            long beneficiaryAccountId,
            String beneficiaryAccountNumber,
            String nickname
    ) throws Exception {

        String sql = """
        INSERT INTO beneficiaries
        (user_id, from_account_id, beneficiary_account_id,
         beneficiary_account_number, nickname)
        VALUES (?, ?, ?, ?, ?)
    """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, fromAccountId);
            ps.setLong(3, beneficiaryAccountId);
            ps.setString(4, beneficiaryAccountNumber);
            ps.setString(5, nickname);
            ps.executeUpdate();
        }
    }

    public int deleteBeneficiary(
            long beneficiaryId,
            long fromAccountId
    ) throws Exception {

        String sql = """
        DELETE FROM beneficiaries
        WHERE beneficiary_id = ?
          AND from_account_id = ?
    """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, beneficiaryId);
            ps.setLong(2, fromAccountId);
            return ps.executeUpdate();
        }
    }

    public boolean existsForAccount(
            long fromAccountId,
            String beneficiaryAccountNumber
    ) throws Exception {

        String sql = """
        SELECT 1
        FROM beneficiaries
        WHERE from_account_id = ?
          AND beneficiary_account_number = ?
    """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, fromAccountId);
            ps.setString(2, beneficiaryAccountNumber);

            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    public List<Beneficiary> getByFromAccount(long fromAccountId) throws Exception {

        String sql = """
        SELECT beneficiary_account_id,
               beneficiary_id,
               beneficiary_account_number,
               nickname
        FROM beneficiaries
        WHERE from_account_id = ?
        ORDER BY created_at DESC
    """;

        List<Beneficiary> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, fromAccountId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Beneficiary b = new Beneficiary();
                b.setBeneficiaryAccountId(rs.getLong("beneficiary_account_id"));
                b.setBeneficiaryId(rs.getLong("beneficiary_id"));
                b.setBeneficiaryAccountNumber(
                        rs.getString("beneficiary_account_number")
                );
                b.setNickname(rs.getString("nickname"));
                list.add(b);
            }
        }
        return list;
    }

    public Long getFromAccountId(long beneficiaryId) throws Exception {

        String sql = """
        SELECT from_account_id
        FROM beneficiaries
        WHERE beneficiary_id = ?
    """;

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, beneficiaryId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getLong("from_account_id");
            }
            return null;
        }
    }

}
