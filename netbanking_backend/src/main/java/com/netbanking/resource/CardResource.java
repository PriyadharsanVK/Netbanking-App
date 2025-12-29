package com.netbanking.resource;

import com.netbanking.dto.CardDecision;
import com.netbanking.dto.CardRequest;
import com.netbanking.model.Card;
import com.netbanking.service.CardService;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;

@Path("/cards")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CardResource {

    private final CardService cardService = new CardService();

    /* ================= USER ================= */

    /**
     * Get cards for an account
     */
    @GET
    @Path("/accounts/{accountId}/my")
    public Response getCards(
            @PathParam("accountId") long accountId
    ) {
        try {
            List<Card> cards =
                    cardService.getCardsForAccount(accountId);
            return Response.ok(cards).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    /**
     * Request new card (DEBIT / CREDIT)
     */
    @POST
    @Path("/accounts/{accountId}/card-request")
    public Response requestCard(
            @PathParam("accountId") long accountId,
            CardRequest payload
    ) {
        try {
            String cardType = payload.getCardType();

            if (cardType == null || cardType.isBlank()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Card type is required"))
                        .build();
            }

            cardService.requestCard(accountId, cardType);

            return Response.ok(
                    Map.of("message", "Card request submitted")
            ).build();

        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    /* ================= ADMIN ================= */

    /**
     * Get pending card requests
     */
    @GET
    @Path("/admin/card-requests")
    public Response getCardRequests(@QueryParam("status") String status) {
        if (status == null || status.isBlank()) {
            List<Card> cards = cardService.getPendingCardRequests();
            return Response.ok(cards).build();
        }
        List<Card> cards = cardService.getRejectedCardRequests();
        return Response.ok(cards).build();
    }

    /**
     * Approve / Reject card request
     */
    @POST
    @Path("/admin/card-requests/{cardId}/decision")
    public Response decideCard(
            @PathParam("cardId") long cardId,
            CardDecision payload
    ) {
        try {
            boolean approve = payload.isApprove();

            cardService.decideCardRequest(cardId, approve);

            return Response.ok(
                    Map.of("message",
                            approve ? "Card approved" : "Card rejected")
            ).build();

        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }
}
