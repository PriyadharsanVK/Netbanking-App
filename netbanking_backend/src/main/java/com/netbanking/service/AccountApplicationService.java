package com.netbanking.service;

import com.netbanking.dao.AccountApplicationDAO;
import com.netbanking.dto.AccountApplicationRequest;
import com.netbanking.dto.AccountApplicationView;
import com.netbanking.model.AccountApplication;
import com.netbanking.util.DBUtil;

import java.sql.Connection;
import java.util.List;

public class AccountApplicationService {
    private AccountApplicationDAO accountApplicationDAO;
    private AccountService accountService;

    public AccountApplicationService() {
        this.accountApplicationDAO = new AccountApplicationDAO();
        this.accountService = new AccountService();
    }

    public void applyForAccount(AccountApplicationRequest request) throws Exception {

        if (request.getPhone().length() < 10) {
            throw new IllegalArgumentException("Invalid phone number");
        }

        accountApplicationDAO.createApplication(request);
    }

    public List<AccountApplicationView> getApplications(
            String status,
            String search,
            String accountType,
            String order,
            int page,
            int size
    ) throws Exception {

        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("Invalid pagination and size values");
        }

        return accountApplicationDAO.fetchApplications(
                status, search, accountType, order, page, size
        );
    }

    public void decideApplication(
            long applicationId,
            boolean approve
    ) throws Exception {

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false); // 🔒 START TRANSACTION

            AccountApplication app =
                    accountApplicationDAO.fetchById(conn, applicationId);

            if (app == null || !"PENDING".equals(app.getStatus())) {
                throw new IllegalStateException("Invalid application state");
            }

            if (approve) {
                // 1. Approve application
                accountApplicationDAO.updateStatus(
                        conn, applicationId, "APPROVED"
                );

                // 2. Create bank account
                accountService.createAccountTransactional(
                        conn,
                        app.getUserId(),
                        app.getAccountType()
                );
            } else {
                // Reject only
                accountApplicationDAO.updateStatus(
                        conn, applicationId, "REJECTED"
                );
            }

            conn.commit(); // ✅ SUCCESS
        }
    }

}
