package org.acme.controller;

import io.quarkus.panache.common.Sort;
import io.quarkus.security.Authenticated;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.entity.User;
import org.acme.models.ApiResponse;

import java.util.List;

@Path("/api/v1/halls")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CreatorHallController {

//    @GET
//    @Path("/hall-of-fame")
//    public List<User> getHallOfFame() {
//        // Panache query for the top 10 most-starred users
//        return User.findAll(Sort.by("stars").descending()).firstResult(0).maxResults(10).list();
//    }

    @GET
    @Path("/hall-of-fame")
    @Authenticated
    public Response hallOfFame() {

        // List<User> top10 = User.findAll(Sort.by("stars").descending());

        var payload = "";

        var response = new ApiResponse<>();
        response.setCode("2000");
        response.setMessage("Hall of fame");
        response.setData(payload);

        return Response.ok().entity(response).build();

    }

    public void hallOfShame() {}

}
