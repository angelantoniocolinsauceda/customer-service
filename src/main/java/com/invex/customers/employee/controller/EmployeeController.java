package com.invex.customers.employee.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.invex.customers.employee.dto.EmployeeResponse;
import com.invex.customers.employee.dto.EmployeeUpdateRequest;
import com.invex.customers.employee.service.EmployeeService;
import com.invex.customers.employee.validation.EmployeeRequestParser;
import io.swagger.v3.oas.annotations.Operation;
import java.net.URI;
import java.util.List;
import javax.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/employees")
public class EmployeeController {
    private final EmployeeService service;
    private final EmployeeRequestParser requestParser;

    public EmployeeController(EmployeeService service, EmployeeRequestParser requestParser) {
        this.service = service;
        this.requestParser = requestParser;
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
    @Operation(summary = "Create one employee or a batch of employees", description = "Accepts one JSON object or an array of up to 100 objects. The batch is atomic.")
    public ResponseEntity<?> create(@RequestBody JsonNode body) {
        List<EmployeeResponse> created = service.create(requestParser.parse(body));
        if (body.isObject()) {
            return ResponseEntity.created(URI.create("/employees/" + created.get(0).id())).body(created.get(0));
        }
        return ResponseEntity.status(201).body(created);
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
