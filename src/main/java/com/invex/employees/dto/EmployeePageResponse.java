package com.invex.employees.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import org.springframework.data.domain.Page;

@Schema(description = "Page of employees with navigation metadata")
public record EmployeePageResponse(List<EmployeeResponse> content, int page, int size,
                                   long totalElements, int totalPages) {
    public static EmployeePageResponse from(Page<EmployeeResponse> result) {
        return new EmployeePageResponse(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }
}
