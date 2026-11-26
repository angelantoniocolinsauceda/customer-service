package com.invex.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employees.domain.EmployeeConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Schema(description = "Fields to update; omitted or null fields retain their current values")
public record EmployeeUpdateRequest(
        @Pattern(regexp = EmployeeConstraints.NON_BLANK_PATTERN) @Size(max = EmployeeConstraints.MAX_NAME_LENGTH) String firstName,
        @Size(max = EmployeeConstraints.MAX_NAME_LENGTH) String middleName,
        @Pattern(regexp = EmployeeConstraints.NON_BLANK_PATTERN) @Size(max = EmployeeConstraints.MAX_NAME_LENGTH) String paternalSurname,
        @Size(max = EmployeeConstraints.MAX_NAME_LENGTH) String maternalSurname,
        @Min(EmployeeConstraints.MIN_AGE) @Max(EmployeeConstraints.MAX_AGE) Integer age,
        @Pattern(regexp = EmployeeConstraints.NON_BLANK_PATTERN) @Size(max = EmployeeConstraints.MAX_SEX_LENGTH) String sex,
        @Schema(description = "Birth date in dd-MM-yyyy format", type = "string", example = "01-01-1996")
        @PastOrPresent @JsonFormat(pattern = EmployeeConstraints.BIRTH_DATE_PATTERN) LocalDate birthDate,
        @Pattern(regexp = EmployeeConstraints.NON_BLANK_PATTERN) @Size(max = EmployeeConstraints.MAX_POSITION_LENGTH) String position,
        Boolean active) {
    @AssertTrue(message = "at least one field must be supplied")
    public boolean isNonEmpty() {
        return firstName != null || middleName != null || paternalSurname != null || maternalSurname != null
                || age != null || sex != null || birthDate != null || position != null || active != null;
    }
}
