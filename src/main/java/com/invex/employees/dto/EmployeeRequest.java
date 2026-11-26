package com.invex.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employees.domain.EmployeeConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Size;

@Schema(description = "Data required to register an employee")
public record EmployeeRequest(
        @Schema(description = "First given name", example = "Ana")
        @NotBlank @Size(max = EmployeeConstraints.MAX_NAME_LENGTH) String firstName,
        @Schema(description = "Second given name, if any", example = "Maria")
        @Size(max = EmployeeConstraints.MAX_NAME_LENGTH) String middleName,
        @Schema(description = "Paternal surname", example = "Garcia")
        @NotBlank @Size(max = EmployeeConstraints.MAX_NAME_LENGTH) String paternalSurname,
        @Schema(description = "Maternal surname, if any", example = "Lopez")
        @Size(max = EmployeeConstraints.MAX_NAME_LENGTH) String maternalSurname,
        @Schema(description = "Age in years", example = "30")
        @NotNull @Min(EmployeeConstraints.MIN_AGE) @Max(EmployeeConstraints.MAX_AGE) Integer age,
        @Schema(description = "Sex as supplied by the client", example = "FEMALE")
        @NotBlank @Size(max = EmployeeConstraints.MAX_SEX_LENGTH) String sex,
        @Schema(description = "Birth date in dd-MM-yyyy format", type = "string", example = "01-01-1996")
        @NotNull @PastOrPresent @JsonFormat(pattern = EmployeeConstraints.BIRTH_DATE_PATTERN) LocalDate birthDate,
        @Schema(description = "Job position", example = "Engineer")
        @NotBlank @Size(max = EmployeeConstraints.MAX_POSITION_LENGTH) String position,
        @Schema(description = "Whether the employee is active", example = "true")
        @NotNull Boolean active) { }
