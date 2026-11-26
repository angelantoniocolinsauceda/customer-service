package com.invex.employees.controller;

import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeePageResponse;
import com.invex.employees.dto.EmployeeUpdateRequest;
import com.invex.employees.domain.EmployeeConstraints;
import com.invex.employees.documentation.EmployeeApiExamples;
import com.invex.employees.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import com.invex.employees.exception.ApiError;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

@RestController
@Validated
@RequestMapping("/employees")
@Tag(name = "Employees", description = "Employee registration and management")
@SecurityScheme(name = "basicAuth", type = SecuritySchemeType.HTTP, scheme = "basic")
@SecurityRequirement(name = "basicAuth")
public class EmployeeController {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    /** Returns a page of registered employees ordered by ID. */
    @GetMapping
    @Operation(summary = "List employees", description = "Returns a page ordered by ID. Pages start at 0; size defaults to 20 and cannot exceed 100.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employees returned",
                    content = @Content(schema = @Schema(implementation = EmployeePageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid page parameters",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EmployeePageResponse findAll(
            @RequestParam(defaultValue = EmployeeConstraints.DEFAULT_PAGE) @Min(0) int page,
            @RequestParam(defaultValue = EmployeeConstraints.DEFAULT_PAGE_SIZE)
            @Min(1) @Max(EmployeeConstraints.MAX_PAGE_SIZE) int size) {
        return service.findAll(page, size);
    }

    /** Returns the employee identified by {@code id}. */
    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee found",
                    content = @Content(schema = @Schema(implementation = EmployeeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Malformed employee UUID",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Employee not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EmployeeResponse findById(@Parameter(description = "Employee UUID; the example exists in dev and fresh beta databases",
            example = EmployeeApiExamples.SEEDED_EMPLOYEE_ID)
                                     @Pattern(regexp = EmployeeConstraints.UUID_PATTERN) @PathVariable String id) {
        return service.findById(id);
    }

    /** Finds employees whose full name contains the supplied text. */
    @GetMapping("/search")
    @Operation(summary = "Search employees by name",
            description = "Case-insensitive partial match against the full name. Returns a page ordered by ID; pages start at 0 and size cannot exceed 100.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching employees returned",
                    content = @Content(schema = @Schema(implementation = EmployeePageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Blank name or invalid page parameters",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EmployeePageResponse search(
            @Parameter(description = "Full-name fragment", example = "ana") @RequestParam String name,
            @RequestParam(defaultValue = EmployeeConstraints.DEFAULT_PAGE) @Min(0) int page,
            @RequestParam(defaultValue = EmployeeConstraints.DEFAULT_PAGE_SIZE)
            @Min(1) @Max(EmployeeConstraints.MAX_PAGE_SIZE) int size) {
        return service.search(name, page, size);
    }

    /** Creates one or more employees in one transaction. */
    @PostMapping
    @Operation(summary = "Create one employee or a batch of employees",
            description = "Accepts one JSON object or an array of up to "
                    + EmployeeConstraints.MAX_BATCH_SIZE + " objects. Returns an array in both cases. The batch is atomic.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Employees created",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = EmployeeResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid employee or batch",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<List<EmployeeResponse>> create(
            @RequestBody @NotEmpty @Size(max = EmployeeConstraints.MAX_BATCH_SIZE)
            List<@Valid EmployeeRequest> employees) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(employees));
    }

    /** Replaces the supplied fields of an existing employee. */
    @PutMapping("/{id}")
    @Operation(summary = "Update employee", description = "Updates supplied fields; omitted fields keep their current values.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Employee updated",
                    content = @Content(schema = @Schema(implementation = EmployeeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid update or malformed employee UUID",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Employee not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EmployeeResponse update(@Parameter(description = "Employee UUID returned by POST /employees")
                                   @Pattern(regexp = EmployeeConstraints.UUID_PATTERN) @PathVariable String id,
                                   @Valid @RequestBody EmployeeUpdateRequest request) {
        return service.update(id, request);
    }

    /** Permanently deletes an employee. */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete employee")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Employee deleted"),
            @ApiResponse(responseCode = "400", description = "Malformed employee UUID",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Employee not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Employee UUID returned by POST /employees")
                                       @Pattern(regexp = EmployeeConstraints.UUID_PATTERN) @PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
