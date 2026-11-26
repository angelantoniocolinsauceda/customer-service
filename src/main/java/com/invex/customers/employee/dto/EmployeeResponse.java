package com.invex.customers.employee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.Instant;
import java.time.LocalDate;

public record EmployeeResponse(Long id, String firstName, String middleName, String paternalSurname,
                               String maternalSurname, Integer age, String sex,
                               @JsonFormat(pattern = "dd-MM-yyyy") LocalDate birthDate,
                               String position, Instant createdAt, Boolean active) {
}
