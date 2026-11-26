package com.invex.customers.employee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import javax.validation.constraints.AssertTrue;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public record EmployeeUpdateRequest(
        @Pattern(regexp = ".*\\S.*") @Size(max = 100) String firstName,
        @Size(max = 100) String middleName,
        @Pattern(regexp = ".*\\S.*") @Size(max = 100) String paternalSurname,
        @Size(max = 100) String maternalSurname,
        @Min(0) @Max(120) Integer age,
        @Pattern(regexp = ".*\\S.*") @Size(max = 20) String sex,
        @PastOrPresent @JsonFormat(pattern = "dd-MM-yyyy") LocalDate birthDate,
        @Pattern(regexp = ".*\\S.*") @Size(max = 120) String position,
        Boolean active) {
    @AssertTrue(message = "at least one field must be supplied")
    public boolean isNonEmpty() {
        return firstName != null || middleName != null || paternalSurname != null || maternalSurname != null
                || age != null || sex != null || birthDate != null || position != null || active != null;
    }
}
