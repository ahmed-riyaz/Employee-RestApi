package com.example.employeerestapi.auth;

import io.jsonwebtoken.Claims;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;

/**
 * JAX-RS filter that intercepts every request and checks for a valid JWT token.
 * Requests to /api/auth/** are allowed through without a token.
 */
@Provider
public class JwtAuthFilter implements ContainerRequestFilter {

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String path = requestContext.getUriInfo().getPath();

        // Allow auth endpoints (register / login) without a token
        if (path.startsWith("auth")) {
            return;
        }

        // Extract the Authorization header
        String authHeader = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            requestContext.abortWith(
                    Response.status(Response.Status.UNAUTHORIZED)
                            .entity("{\"error\": \"Missing or invalid Authorization header. Use: Bearer <token>\"}")
                            .build()
            );
            return;
        }

        String token = authHeader.substring("Bearer ".length());

        try {
            Claims claims = JwtUtil.validateToken(token);
            // Store claims in request context so downstream resources can access them
            requestContext.setProperty("username", claims.getSubject());
            requestContext.setProperty("role", claims.get("role", String.class));
        } catch (Exception e) {
            requestContext.abortWith(
                    Response.status(Response.Status.UNAUTHORIZED)
                            .entity("{\"error\": \"Invalid or expired token\"}")
                            .build()
            );
        }
    }
}
