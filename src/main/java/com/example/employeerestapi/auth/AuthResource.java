package com.example.employeerestapi.auth;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.HashMap;
import java.util.Map;

/**
 * REST resource for user registration and login.
 * POST /api/auth/register  — register a new user
 * POST /api/auth/login     — authenticate and receive a JWT token
 */
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    // In-memory user store (no DB, as requested)
    private static final Map<String, User> users = new HashMap<>();

    @POST
    @Path("/register")
    public Response register(AuthRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Username and password are required"))
                    .build();
        }

        if (users.containsKey(request.getUsername())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", "User already exists"))
                    .build();
        }

        User user = new User(request.getUsername(), request.getPassword(), "USER");
        users.put(user.getUsername(), user);

        return Response.status(Response.Status.CREATED)
                .entity(Map.of("message", "User registered successfully"))
                .build();
    }

    @POST
    @Path("/login")
    public Response login(AuthRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Username and password are required"))
                    .build();
        }

        User user = users.get(request.getUsername());

        if (user == null || !user.getPassword().equals(request.getPassword())) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(Map.of("error", "Invalid username or password"))
                    .build();
        }

        String token = JwtUtil.generateToken(user.getUsername(), user.getRole());

        return Response.ok(Map.of(
                "message", "Login successful",
                "token", token
        )).build();
    }
}
