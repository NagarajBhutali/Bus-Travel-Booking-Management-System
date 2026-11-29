package com.example.bustravelbooking.exception;

import java.time.LocalDateTime;
import java.util.Map;

/** Standard JSON error body returned by the API. */
public record ErrorResponse(LocalDateTime timestamp, int status, String error, String message,
                            String path, Map<String, String> fieldErrors) {
}
