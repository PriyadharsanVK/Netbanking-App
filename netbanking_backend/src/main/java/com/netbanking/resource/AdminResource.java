package com.netbanking.resource;

import com.netbanking.dto.AccountApplicationView;
import com.netbanking.dto.AdminCreditRequest;
import com.netbanking.dto.ApplicationDecisionRequest;
import com.netbanking.dto.LoginRequest;
import com.netbanking.model.User;
import com.netbanking.service.AccountApplicationService;
import com.netbanking.service.AdminService;
import com.netbanking.service.UserService;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/admin")
public class AdminResource {

    private final UserService userService = new UserService();
    private final AccountApplicationService accountApplicationService;
    private final AdminService adminService = new AdminService();

    public AdminResource() {
        this.accountApplicationService = new AccountApplicationService();
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response adminLogin(LoginRequest request) {

        try {
            User admin = userService.loginAdmin(
                    request.getEmail(),
                    request.getPassword()
            );

            if (admin == null) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\": \"Invalid admin credentials\"}")
                        .build();
            }
            return Response.ok(
                    "{ \"message\": \"Admin login successful\", " +
                            "\"adminId\": " + admin.getUserId() + " }"
            ).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity("{\"error\": \"Admin login failed\"}")
                    .build();
        }
    }
    @GET
    @Path("/account-applications")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAccountApplications(
            @QueryParam("status") @DefaultValue("PENDING") String status,
            @QueryParam("search") String search,
            @QueryParam("accountType") String accountType,
            @QueryParam("order") @DefaultValue("desc") String order,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("5") int size
    ) {

        try {
            List<AccountApplicationView> applications =
                    accountApplicationService.getApplications(
                            status, search, accountType, order, page, size
                    );

            return Response.ok(applications).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity("{\"error\": \"Unable to fetch applications\"}")
                    .build();
        }
    }

    @POST
    @Path("/account-applications/decision")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response decideApplication(
            ApplicationDecisionRequest request
    ) {
        try {
            accountApplicationService.decideApplication(
                    request.getApplicationId(),
                    request.isApprove()
            );

            return Response.ok(
                    "{\"message\": \"Decision applied successfully\"}"
            ).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity("{\"error\": \"Decision failed\"}")
                    .build();
        }
    }

    @POST
    @Path("/credit-account")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response creditAccount(AdminCreditRequest request) {

        try {
            adminService.creditAccountByAdmin(
                    request.getAccountId(),
                    request.getAmount(),
                    request.getRemarks()
            );

            return Response.ok(
                    "{\"message\": \"Account credited successfully\"}"
            ).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity("{\"error\": \"Credit failed\"}")
                    .build();
        }
    }

    @GET
    @Path("/accounts")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllAccounts(
            @QueryParam("search") String search,
            @QueryParam("status") String status,
            @QueryParam("accountType") String accountType,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size
    ) {
        try {
            return Response.ok(
                    adminService.getAllAccountsForAdmin(
                            search, status, accountType, page, size
                    )
            ).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity("{\"error\":\"Failed to fetch accounts\"}")
                    .build();
        }
    }


    @PUT
    @Path("/accounts/{accountId}/status")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateAccountStatus(
            @PathParam("accountId") long accountId,
            Map<String, String> body
    ) {
        try {
            String status = body.get("status");
            adminService.changeAccountStatus(accountId, status);
            return Response.ok().build();

        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

}
