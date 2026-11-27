package org.example;

public record RegistrarProfile(
        String login,
        String role,
        String createdAt,
        String firstName,
        String middleName,
        String lastName
) {}
