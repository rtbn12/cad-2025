package org.example;

public record CsrfResponse(
        String token,
        String parameterName,
        String headerName
) {}
