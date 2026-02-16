package com.mikkito.administrator.dto;

import java.time.OffsetDateTime;
import java.util.Map;

public record ApiErrorResponse(
        int status,
        String message,
        OffsetDateTime timestamp,
        Map<String, String> fieldErrors
) {}
