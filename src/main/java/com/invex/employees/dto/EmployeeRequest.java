package com.invex.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employees.domain.EmployeeConstraints;
import java.time.LocalDate;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Size;

public record EmployeeRequest(
        @NotBlank @Size(max = EmployeeConstraints.MAX_NAME_LENGTH) String firstName,
        @Size(max = EmployeeConstraints.MAX_NAME_LENGTH) String middleName,
        @NotBlank @Size(max = EmployeeConstraints.MAX_NAME_LENGTH) String paternalSurname,
        @Size(max = EmployeeConstraints.MAX_NAME_LENGTH) String maternalSurname,
        @NotNull @Min(EmployeeConstraints.MIN_AGE) @Max(EmployeeConstraints.MAX_AGE) Integer age,
        @NotBlank @Size(max = EmployeeConstraints.MAX_SEX_LENGTH) String sex,
        @NotNull @PastOrPresent @JsonFormat(pattern = EmployeeConstraints.BIRTH_DATE_PATTERN) LocalDate birthDate,
        @NotBlank @Size(max = EmployeeConstraints.MAX_POSITION_LENGTH) String position,
        @NotNull Boolean active) { }
