package com.invex.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employees.domain.EmployeeConstraints;
import com.invex.employees.documentation.EmployeeApiExamples;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;

@Schema(description = "Employee returned by the API")
public record EmployeeResponse(@Schema(description = "Generated UUID identifier; the example is present in seeded environments",
                               example = EmployeeApiExamples.SEEDED_EMPLOYEE_ID) String id,
                               String firstName, String middleName, String paternalSurname,
                               String maternalSurname, Integer age, String sex,
                               @Schema(description = "Birth date in dd-MM-yyyy format", type = "string", example = "01-01-1996")
                               @JsonFormat(pattern = EmployeeConstraints.BIRTH_DATE_PATTERN) LocalDate birthDate,
                               String position,
                               @Schema(description = "Automatic registration timestamp in UTC", example = "2026-11-26T20:00:00Z")
                               Instant createdAt, Boolean active) {
}
