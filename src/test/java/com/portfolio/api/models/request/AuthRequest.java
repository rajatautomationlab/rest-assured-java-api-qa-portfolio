package com.portfolio.api.models.request;

public record AuthRequest(
        String username,
        String password
) {
    @Override
    public String toString() {
        return "AuthRequest[credentials=REDACTED]";
    }
}