package com.invex.employees.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.invex.employees.serialization.EmployeeCreateRequestDeserializer;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

@JsonDeserialize(using = EmployeeCreateRequestDeserializer.class)
public record EmployeeCreateRequest(
        @NotEmpty @Size(max = 100) List<@Valid EmployeeRequest> employees,
        boolean single) { }
