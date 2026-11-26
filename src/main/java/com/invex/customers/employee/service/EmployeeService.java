package com.invex.customers.employee.service;

import com.invex.customers.employee.dto.EmployeeRequest;
import com.invex.customers.employee.dto.EmployeeResponse;
import com.invex.customers.employee.dto.EmployeeUpdateRequest;
import com.invex.customers.employee.domain.Employee;
import com.invex.customers.employee.exception.EmployeeNotFoundException;
import com.invex.customers.employee.mapper.EmployeeMapper;
import com.invex.customers.employee.persistence.EmployeeRepository;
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
    public EmployeeResponse findById(Long id) { return mapper.toResponse(findEntity(id)); }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> search(String name) {
        if (name == null || name.isBlank()) throw new org.springframework.web.server.ResponseStatusException(
                org.springframework.http.HttpStatus.BAD_REQUEST, "name must not be blank");
        return repository.searchByName(name.trim()).stream().map(mapper::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public List<EmployeeResponse> create(List<EmployeeRequest> requests) {
        List<Employee> employees = requests.stream().map(mapper::toEntity).collect(Collectors.toList());
        return repository.saveAll(employees).stream().map(mapper::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {
        Employee employee = findEntity(id);
        if (request.firstName() != null) employee.setFirstName(request.firstName());
        if (request.middleName() != null) employee.setMiddleName(request.middleName());
        if (request.paternalSurname() != null) employee.setPaternalSurname(request.paternalSurname());
        if (request.maternalSurname() != null) employee.setMaternalSurname(request.maternalSurname());
        if (request.age() != null) employee.setAge(request.age());
        if (request.sex() != null) employee.setSex(request.sex());
        if (request.birthDate() != null) employee.setBirthDate(request.birthDate());
        if (request.position() != null) employee.setPosition(request.position());
        if (request.active() != null) employee.setActive(request.active());
        return mapper.toResponse(repository.save(employee));
    }

    @Transactional
    public void delete(Long id) { repository.delete(findEntity(id)); }

    private Employee findEntity(Long id) {
        return repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
