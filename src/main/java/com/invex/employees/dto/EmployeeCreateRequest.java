package com.invex.employees.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.invex.employees.serialization.EmployeeCreateRequestDeserializer;
import com.invex.employees.domain.EmployeeConstraints;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

@JsonDeserialize(using = EmployeeCreateRequestDeserializer.class)
public record EmployeeCreateRequest(
        @NotEmpty @Size(max = EmployeeConstraints.MAX_BATCH_SIZE) List<@Valid EmployeeRequest> employees,
        boolean single) { }
