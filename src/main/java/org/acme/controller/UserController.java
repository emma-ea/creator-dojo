package org.acme.controller;

import io.quarkus.security.Authenticated;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.entity.User;
import org.acme.models.ApiResponse;
import org.acme.models.payloads.UserPayload;
import org.acme.util.Functions;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.List;
import java.util.Optional;

@Path("/api/v1/users")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class UserController {

    @Inject
    private JsonWebToken jwt;

    @GET
    @Path("/me")
    @Authenticated
    public Response me() {
        String email = jwt.getClaim("email");
//
//        Optional<User> optUser = User.findByEmail(email);
//        if (optUser.isEmpty()) {
//            var response = new ApiResponse<>();
//            response.setCode("4001");
//            response.setMessage("Unauthenticated");
//            return Response.status(401).entity(response).build();
//        }

        User user = Functions.resolveUser(email);

        UserPayload payload = new UserPayload();
        payload.setEmail(user.getEmail());
        payload.setUsername(user.getUsername());

        ApiResponse<UserPayload> response = new ApiResponse<>();
        response.setCode("2000");
        response.setMessage("Account retrieved");
        response.setData(payload);
        return Response.ok().entity(response).build();

    }

    @GET
    @RolesAllowed({"admin"})
    public Response users() {

        List<UserPayload> payload = User.streamAll().map((u) -> {
            User us = (User) u;
            UserPayload up = new UserPayload();
            up.setStatus(us.getStatus());
            up.setStars(us.getStars());
            up.setEmail(us.getEmail());
            up.setUsername(us.getUsername());
            return up;
        }).toList();

        ApiResponse<List<UserPayload>> response = new ApiResponse<>();
        response.setCode("2000");
        response.setMessage("Accounts retrieved");
        response.setData(payload);
        return Response.ok().entity(response).build();
    }

}
