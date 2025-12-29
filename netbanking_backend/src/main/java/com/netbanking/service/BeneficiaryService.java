package com.netbanking.service;

import com.netbanking.dao.AccountDAO;
import com.netbanking.dao.BeneficiaryDAO;
import com.netbanking.dto.AddBeneficiaryRequest;
import com.netbanking.model.Account;
import com.netbanking.model.Beneficiary;
import com.netbanking.util.DBUtil;

import java.sql.Connection;
import java.util.List;

public class BeneficiaryService {

    private final BeneficiaryDAO beneficiaryDAO = new BeneficiaryDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    /* =========================================================
       ADD BENEFICIARY (ACCOUNT-SCOPED)
       ========================================================= */
    public void addBeneficiary(
            long userId,
            AddBeneficiaryRequest request
    ) throws Exception {

        long fromAccountId = request.getFromAccountId();

        // 1️⃣ Ensure from-account belongs to user
        if (!accountDAO.isAccountOwnedByUser(userId, fromAccountId)) {
            throw new IllegalStateException("Unauthorized account access");
        }

        try (Connection conn = DBUtil.getConnection()) {

            // 2️⃣ Ensure beneficiary account exists
            Account beneficiaryAccount =
                    accountDAO.findByAccountNumber(
                            conn,
                            request.getBeneficiaryAccountNumber()
                    );

            if (beneficiaryAccount == null) {
                throw new IllegalArgumentException(
                        "Beneficiary account does not exist"
                );
            }

            // 3️⃣ Prevent duplicate beneficiary for same account
            if (beneficiaryDAO.existsForAccount(
                    fromAccountId,
                    request.getBeneficiaryAccountNumber()
            )) {
                throw new IllegalArgumentException(
                        "Beneficiary already exists for this account"
                );
            }

            // 4️⃣ Insert beneficiary
            beneficiaryDAO.addBeneficiary(
                    conn,
                    fromAccountId,
                    userId,
                    beneficiaryAccount.getAccountId(),
                    request.getBeneficiaryAccountNumber(),
                    request.getNickname()
            );
        }
    }

    /* =========================================================
       VIEW BENEFICIARIES FOR ACCOUNT
       ========================================================= */
    public List<Beneficiary> getBeneficiaries(
            long userId,
            long fromAccountId
    ) throws Exception {

        // Ensure account ownership
        if (!accountDAO.isAccountOwnedByUser(userId, fromAccountId)) {
            throw new IllegalStateException("Unauthorized access");
        }

        return beneficiaryDAO.getByFromAccount(fromAccountId);
    }

    /* =========================================================
       DELETE BENEFICIARY (ACCOUNT-SCOPED)
       ========================================================= */
    public void deleteBeneficiary(
            long userId,
            long beneficiaryId
    ) throws Exception {

        // Find owning from-account
        Long fromAccountId =
                beneficiaryDAO.getFromAccountId(beneficiaryId);

        if (fromAccountId == null) {
            throw new IllegalArgumentException("Beneficiary not found");
        }

        // Ensure user owns that account
        if (!accountDAO.isAccountOwnedByUser(userId, fromAccountId)) {
            throw new IllegalStateException("Unauthorized delete attempt");
        }

        int rows =
                beneficiaryDAO.deleteBeneficiary(
                        beneficiaryId,
                        fromAccountId
                );

        if (rows == 0) {
            throw new IllegalStateException("Delete failed");
        }
    }
}
