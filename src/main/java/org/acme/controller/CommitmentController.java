package org.acme.controller;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.entity.Commitment;
import org.acme.entity.User;
import org.acme.entity.UserCommitment;
import org.acme.entity.enums.Frequency;
import org.acme.models.ApiResponse;
import org.acme.models.payloads.CommitmentRequest;
import org.acme.models.payloads.CommitmentResponse;
import org.acme.util.Functions;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.List;

@Path("/api/v1/commitment")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CommitmentController {

    @Inject
    private JsonWebToken jwt;

    @POST
    @Authenticated
    @Transactional
    public Response createNew(CommitmentRequest request) {

        User user = Functions.resolveUser(jwt.getClaim("email"));

        Commitment commitment = new Commitment();
        commitment.setDescription(request.getDescription());
        commitment.setName(request.getName());
        commitment.setMilestone(request.getMilestone());
        commitment.setFrequency(Frequency.valueOf(request.getFrequency()));

        commitment.persist();

        UserCommitment userCommitment = new UserCommitment();
        userCommitment.setCommitment(commitment);
        userCommitment.setUser(user);
        userCommitment.setStartDate(request.getStartDate());

        userCommitment.persist();

        CommitmentResponse payload = new CommitmentResponse();
        payload.setStartDate(userCommitment.getStartDate());
        payload.setDescription(commitment.getDescription());
        payload.setName(commitment.getName());
        payload.setStars(userCommitment.getStarsEarned());

        var response = new ApiResponse<>();
        response.setCode("2000");
        response.setMessage("Commitment created successfully");
        response.setData(payload);
        return Response.ok().entity(response).build();
    }

    @GET
    @Authenticated
    public Response retrieveCommitments() {

        User user = Functions.resolveUser(jwt.getClaim("email"));
        List<UserCommitment> commitments = UserCommitment.findAllByUser(user);

        return fetchCommitments(commitments);
    }

    @GET
    @Path("/discover")
    @Authenticated
    public Response discovery() {

        User user = Functions.resolveUser(jwt.getClaim("email"));
        List<UserCommitment> commitments = UserCommitment.findAllExceptUser(user);

        return fetchCommitments(commitments);
    }

    private Response fetchCommitments(List<UserCommitment> commitments) {
        List<CommitmentResponse> payload = commitments.stream().map((c) -> {
            var uc = new CommitmentResponse();
            uc.setName(c.getCommitment().getName());
            uc.setDescription(c.getCommitment().getDescription());
            uc.setStars(c.getStarsEarned());
            uc.setStartDate(c.getStartDate());
            uc.setCreator(c.getUser().getUsername());
            return uc;
        }).toList();

        var response = new ApiResponse<>();
        response.setMessage("Retrieved commitments");
        response.setCode("2000");
        response.setData(payload);
        return Response.ok().entity(response).build();
    }

    @GET
    @Path("/frequencies")
    public Response listFrequency() {
        var response = new ApiResponse<>();
        response.setCode("2000");
        response.setMessage("Commitment frequency retrieved");
        response.setData(Frequency.values());
        return Response.ok().entity(response).build();
    }

    public Response updateCommitment() {
        return Response.ok().build();
    }

}
