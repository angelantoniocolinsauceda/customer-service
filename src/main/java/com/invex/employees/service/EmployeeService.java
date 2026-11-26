package com.invex.employees.service;

import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeeUpdateRequest;
import com.invex.employees.domain.Employee;
import com.invex.employees.exception.EmployeeNotFoundException;
import com.invex.employees.exception.InvalidEmployeeRequestException;
import com.invex.employees.mapper.EmployeeMapper;
import com.invex.employees.persistence.EmployeeRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {
    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;

    public EmployeeService(EmployeeRepository repository, EmployeeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream().map(mapper::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(String id) { return mapper.toResponse(findEntity(id)); }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> search(String name) {
        if (name == null || name.isBlank()) throw new InvalidEmployeeRequestException("name must not be blank");
        return repository.searchByName(name.trim()).stream().map(mapper::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public List<EmployeeResponse> create(List<EmployeeRequest> requests) {
        List<Employee> employees = requests.stream().map(mapper::toEntity).collect(Collectors.toList());
        return repository.saveAll(employees).stream().map(mapper::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public EmployeeResponse update(String id, EmployeeUpdateRequest request) {
        Employee employee = findEntity(id);
        mapper.applyUpdate(employee, request);
        return mapper.toResponse(repository.save(employee));
    }

    @Transactional
    public void delete(String id) { repository.delete(findEntity(id)); }

    private Employee findEntity(String id) {
        return repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
