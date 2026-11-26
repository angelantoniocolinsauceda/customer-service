package com.invex.customers.employee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Size;

public record EmployeeRequest(
        @NotBlank @Size(max = 100) String firstName,
        @Size(max = 100) String middleName,
        @NotBlank @Size(max = 100) String paternalSurname,
        @Size(max = 100) String maternalSurname,
        @NotNull @Min(0) @Max(120) Integer age,
        @NotBlank @Size(max = 20) String sex,
        @NotNull @PastOrPresent @JsonFormat(pattern = "dd-MM-yyyy") LocalDate birthDate,
        @NotBlank @Size(max = 120) String position,
        @NotNull Boolean active) { }
