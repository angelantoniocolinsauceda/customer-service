package com.invex.employees.exception;

import java.time.Instant;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Standard API error response")
public record ApiError(Instant timestamp, int status, String error, List<String> details) { }
