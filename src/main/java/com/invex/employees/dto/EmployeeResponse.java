package com.invex.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employees.domain.EmployeeConstraints;
import java.time.Instant;
import java.time.LocalDate;

public record EmployeeResponse(Long id, String firstName, String middleName, String paternalSurname,
                               String maternalSurname, Integer age, String sex,
                               @JsonFormat(pattern = EmployeeConstraints.BIRTH_DATE_PATTERN) LocalDate birthDate,
                               String position, Instant createdAt, Boolean active) {
}
