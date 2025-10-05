package org.acme.controller;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.entity.ActivityPost;
import org.acme.entity.UserCommitment;
import org.acme.models.ApiResponse;
import org.acme.models.payloads.ActivityPostRequest;
import org.acme.models.payloads.ActivityPostResponse;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Path("/api/v1/activity")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ActivityPostController {

    @Inject
    private JsonWebToken jwt;

    @POST
    @Path("/post")
    @Authenticated
    @Transactional
    public Response postActivity(ActivityPostRequest request) {

        Optional<UserCommitment> optComm = UserCommitment.findByIdOptional(request.getUserCommitment());

        if (optComm.isEmpty()) {
            var response = new ApiResponse<>();
            response.setMessage("Could not post activity for commitment");
            response.setCode("4000");
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();
        }

        UserCommitment commitment = optComm.get();

        commitment.setLastPostedDate(LocalDate.now());

        commitment.persist();

        ActivityPost post = new ActivityPost();
        post.setContentUrl(request.getActivityUrl());
        post.setTimestamp(LocalDateTime.now());
        post.setUserCommitment(commitment);

        post.persist();

        var response = getObjectApiResponse(post);
        return Response.ok().entity(response).build();

    }

    private static ApiResponse<Object> getObjectApiResponse(ActivityPost post) {
        var payload = new ActivityPostResponse();
        payload.setCommitmentStars(post.getUserCommitment().getStarsEarned());
        payload.setActivityUrl(post.getContentUrl());
        payload.setMissedCount(post.getUserCommitment().getMissedCount());
        payload.setCommitmentName(post.getUserCommitment().getCommitment().getName());
        payload.setCommitmentDescription(post.getUserCommitment().getCommitment().getDescription());

        var response = new ApiResponse<>();
        response.setCode("2000");
        response.setMessage("Activity post created successfully");
        response.setData(payload);
        return response;
    }

    @GET
    @Path("/{commitment}")
    public Response activities(@PathParam("commitment") String commitmentId) {

        UserCommitment commitment = UserCommitment.findById(commitmentId);

        List<ActivityPost> activities = ActivityPost.list("userCommitment", commitment);

        List<ActivityPostResponse> payload = activities.stream().map((a) -> {
            var act = new ActivityPostResponse();
            act.setCommitmentStars(a.getUserCommitment().getStarsEarned());
            act.setActivityUrl(a.getContentUrl());
            act.setMissedCount(a.getUserCommitment().getMissedCount());
            act.setCommitmentName(a.getUserCommitment().getCommitment().getName());
            act.setCommitmentDescription(a.getUserCommitment().getCommitment().getDescription());
            return act;
        }).toList();

        var response = new ApiResponse<List<ActivityPostResponse>>();
        response.setCode("2000");
        response.setMessage("Commitment activities retrieved");
        response.setData(payload);

        return Response.ok().entity(response).build();

    }

}
