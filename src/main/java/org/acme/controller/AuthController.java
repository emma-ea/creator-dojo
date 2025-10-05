package org.acme.controller;

import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.entity.User;
import org.acme.entity.enums.Status;
import org.acme.models.ApiResponse;
import org.acme.models.payloads.*;
import org.acme.service.UserService;
import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

@Path("/api/v1/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AuthController {

    @Inject
    UserService userService;

    @POST
    @Path("/login")
    @Transactional
    public Response login(LoginRequest request) {

        Optional<User> optUser = User.findByEmail(request.getEmail());

        if (optUser.isEmpty()) {
            var response = new ApiResponse<>();
            response.setMessage("User with email not found");
            response.setCode("4000");
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();
        }

        User user = optUser.get();

        if (!BCrypt.checkpw(request.getPassword(), user.getPasswordHash())) {
            var response = new ApiResponse<>();
            response.setMessage("Authorization failed for user");
            response.setCode("4001");
            return Response.status(Response.Status.UNAUTHORIZED).entity(response).build();
        }

        String token = userService.issueJwtToken(user);
        user = userService.refreshToken(user);
        user.setLastLogin(LocalDateTime.now());

        user.persist();

        UserPayload authUser = new UserPayload();
        authUser.setUsername(user.getUsername());
        authUser.setStatus(user.getStatus());
        authUser.setStars(user.getStars());
        authUser.setEmail(user.getEmail());

        LoginResponse payload = new LoginResponse();
        payload.setUser(authUser);
        payload.setAccessToken(token);
        payload.setRefreshToken(user.getRefreshToken());

        ApiResponse<LoginResponse> response = new ApiResponse<>();
        response.setMessage("Account login success");
        response.setCode("2000");
        response.setData(payload);
        return Response.ok().entity(response).build();
    }

    @POST
    @Path("/register")
    @Transactional
    public Response signup(RegisterRequest request) {

        System.out.println("signup >>>>>>>>>>>>>>");
        Optional<User> optUser = User.findByEmail(request.getEmail());
        if (optUser.isPresent()) {
            var response = new ApiResponse<>();
            response.setMessage("User with email already exists");
            response.setCode("4000");
            return Response.status(Response.Status.BAD_REQUEST).entity(response).build();
        }

        String hashed = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());

        User user = new User();
        user.setEmail(request.getEmail());
        user.setUsername(request.getUsername());
        user.setPasswordHash(hashed);
        user.setStars(0);
        user.setStatus(Status.ACTIVE);
        user.persist();

        String token = userService.issueJwtToken(user);
        user = userService.refreshToken(user);

        user.persist();

        UserPayload authUser = new UserPayload();
        authUser.setUsername(user.getUsername());
        authUser.setStatus(user.getStatus());
        authUser.setStars(user.getStars());
        authUser.setEmail(user.getEmail());

        RegisterResponse payload = new RegisterResponse();
        payload.setUser(authUser);
        payload.setAccessToken(token);
        payload.setRefreshToken(user.getRefreshToken());

        ApiResponse<RegisterResponse> response = new ApiResponse<>();
        response.setMessage("Account creation success");
        response.setCode("2000");
        response.setData(payload);

        return Response.ok().entity(response).build();
    }

}
