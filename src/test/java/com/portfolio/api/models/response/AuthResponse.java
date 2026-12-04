package com.portfolio.api.models.response;

public record AuthResponse(
        String token,
        String reason
) {
    @Override
    public String toString() {
        return "AuthResponse[token=REDACTED]";
    }
}