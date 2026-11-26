package com.invex.employees.controller;

import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeeUpdateRequest;
import com.invex.employees.domain.EmployeeConstraints;
import com.invex.employees.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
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
public class EmployeeController {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @GetMapping
    public List<EmployeeResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public EmployeeResponse findById(@PathVariable Long id) { return service.findById(id); }

    @GetMapping("/search")
    public List<EmployeeResponse> search(@RequestParam String name) {
        return service.search(name);
    }

    @PostMapping
    @Operation(summary = "Create one employee or a batch of employees",
            description = "Accepts one JSON object or an array of up to "
                    + EmployeeConstraints.MAX_BATCH_SIZE + " objects. The batch is atomic.")
    public ResponseEntity<List<EmployeeResponse>> create(
            @RequestBody @NotEmpty @Size(max = EmployeeConstraints.MAX_BATCH_SIZE)
            List<@Valid EmployeeRequest> employees) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(employees));
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
