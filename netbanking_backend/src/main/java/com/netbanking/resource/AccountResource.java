package com.netbanking.resource;

import com.netbanking.dto.AddBeneficiaryRequest;
import com.netbanking.dto.BeneficiaryTransferRequest;
import com.netbanking.model.Account;
import com.netbanking.model.Beneficiary;
import com.netbanking.service.AccountService;

import com.netbanking.service.BeneficiaryService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Path("/accounts")
public class AccountResource {

    private final AccountService accountService = new AccountService();
    private final BeneficiaryService beneficiaryService =  new BeneficiaryService();

    @GET
    @Path("/my")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMyAccounts(@QueryParam("userId") long userId) {

        try {
            List<Account> accounts =
                    accountService.getUserAccounts(userId);

            return Response.ok(accounts).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"Unable to fetch accounts\"}")
                    .build();
        }
    }

    @POST
    @Path("/transfer")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response transfer(BeneficiaryTransferRequest request) {

        try {
            long fromAccountId = request.getFromAccountId();
            long toAccountId = request.getToAccountId();
            double amount = request.getAmount();
            accountService.transferToBeneficiary(fromAccountId, toAccountId, BigDecimal.valueOf(amount));

            return Response.ok(
                    "{\"message\": \"Transfer successful\"}"
            ).build();

        } catch (IllegalArgumentException | IllegalStateException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity("{\"error\": \"Transfer failed\"}")
                    .build();
        }
    }

    @GET
    @Path("/{accountId}/transactions")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTransactions(
            @PathParam("accountId") long accountId,
            @QueryParam("userId") long userId,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("10") int size,
            @QueryParam("sort") String sort,
            @QueryParam("order") String order,
            @QueryParam("type") String type,
            @QueryParam("from") String from,
            @QueryParam("to") String to
    ) {

        try {
            LocalDate fromDate =
                    from != null ? LocalDate.parse(from) : null;
            LocalDate toDate =
                    to != null ? LocalDate.parse(to) : null;

            return Response.ok(
                    accountService.getStatement(
                            userId, accountId,
                            page, size, sort, order,
                            type, fromDate, toDate
                    )
            ).build();

        } catch (IllegalStateException e) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity("{\"error\": \"Failed to fetch statement\"}")
                    .build();
        }
    }

    @GET
    @Path("/{accountId}/beneficiaries")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getBeneficiaries(
            @PathParam("accountId") long accountId,
            @QueryParam("userId") long userId
    ) {

        try {
            List<Beneficiary> list =
                    beneficiaryService.getBeneficiaries(userId, accountId);

            return Response.ok(list).build();

        } catch (IllegalStateException e) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity("{\"error\":\"Failed to fetch beneficiaries\"}")
                    .build();
        }
    }

    @POST
    @Path("/{accountId}/beneficiaries")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addBeneficiary(
            @PathParam("accountId") long accountId,
            @QueryParam("userId") long userId,
            AddBeneficiaryRequest request
    ) {

        try {
            request.setFromAccountId(accountId);

            beneficiaryService.addBeneficiary(userId, request);

            return Response.ok(
                    "{\"message\": \"Beneficiary added successfully\"}"
            ).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();

        } catch (IllegalStateException e) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity("{\"error\":\"Failed to add beneficiary\"}")
                    .build();
        }
    }

    @DELETE
    @Path("/{accountId}/beneficiaries/{beneficiaryId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteBeneficiary(
            @PathParam("accountId") long accountId,
            @PathParam("beneficiaryId") long beneficiaryId,
            @QueryParam("userId") long userId
    ) {

        try {
            beneficiaryService.deleteBeneficiary(userId, beneficiaryId);

            return Response.ok(
                    "{\"message\": \"Beneficiary deleted successfully\"}"
            ).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();

        } catch (IllegalStateException e) {
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity("{\"error\":\"Failed to delete beneficiary\"}")
                    .build();
        }
    }

}
