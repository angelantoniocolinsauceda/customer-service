package com.invex.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employees.domain.EmployeeConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Employee returned by the API")
public record EmployeeResponse(@Schema(description = "Generated UUID identifier", example = "550e8400-e29b-41d4-a716-446655440000") String id,
                               String firstName, String middleName, String paternalSurname,
                               String maternalSurname, Integer age, String sex,
                               @Schema(description = "Birth date in dd-MM-yyyy format", type = "string", example = "01-01-1996")
                               @JsonFormat(pattern = EmployeeConstraints.BIRTH_DATE_PATTERN) LocalDate birthDate,
                               String position,
                               @Schema(description = "Automatic registration timestamp in UTC", example = "2026-11-26T20:00:00Z")
                               Instant createdAt, Boolean active) {
}
