package com.netbanking.resource;

import com.netbanking.dto.*;
import com.netbanking.model.User;
import com.netbanking.service.AccountApplicationService;
import com.netbanking.service.UserService;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@Path("/users")
public class UserResource {

    private final UserService userService = new UserService();
    private final AccountApplicationService accountApplicationService;

    public UserResource() {
        this.accountApplicationService = new AccountApplicationService();
    }

    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(RegisterRequest request) {

        try {
            userService.register(
                    request.getName(),
                    request.getEmail(),
                    request.getPassword()
            );

            return Response.ok(Map.of("message", "User registered successfully!")).build();

        }
        catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
        catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", "Registration failed"))
                    .build();
        }
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response userLogin(LoginRequest request) {

        try {
            User user = userService.loginUser(
                    request.getEmail(),
                    request.getPassword()
            );

            if (user == null) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\": \"Invalid user credentials\"}")
                        .build();
            }

            return Response.ok(
                    "{ \"message\": \"User login successful\", " +
                            "\"userId\": " + user.getUserId() + " }"
            ).build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity("{\"error\": \"User login failed\"}")
                    .build();
        }
    }

    @POST
    @Path("/account-application")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response applyForAccount(AccountApplicationRequest request) {

        try {
            accountApplicationService.applyForAccount(request);

            return Response.ok(
                    "{\"message\": \"Account application submitted successfully\"}"
            ).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.serverError()
                    .entity("{\"error\": \"Application failed\"}")
                    .build();
        }
    }
}
