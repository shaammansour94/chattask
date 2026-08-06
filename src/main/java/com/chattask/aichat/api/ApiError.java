package com.chattask.aichat.api;

import java.time.Instant;
import java.util.List;

public record ApiError(
        String message,
        int status,
        List<String> details,
        Instant timestamp
) {
    public static ApiError of(String message, int status, List<String> details) {
        return new ApiError(message, status, details, Instant.now());
    }
}
