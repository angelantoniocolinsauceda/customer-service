package com.invex.customers.employee;

import com.invex.customers.employee.dto.EmployeeRequest;
import com.invex.customers.employee.exception.EmployeeNotFoundException;
import com.invex.customers.employee.mapper.EmployeeMapper;
import com.invex.customers.employee.persistence.EmployeeRepository;
import com.invex.customers.employee.service.EmployeeService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock EmployeeRepository repository;
    @Spy EmployeeMapper mapper = new EmployeeMapper();
    @InjectMocks EmployeeService service;

    @Test void createsAllEmployeesInOneRepositoryCall() {
        EmployeeRequest request = new EmployeeRequest("Ana", null, "Garcia", null, 30, "FEMALE",
                LocalDate.of(1996, 1, 1), "Engineer", true);
        when(repository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        assertEquals(2, service.create(List.of(request, request)).size());
        verify(repository).saveAll(anyList());
    }

    @Test void missingEmployeeThrowsDomainException() {
        when(repository.findById(42L)).thenReturn(Optional.empty());
        assertThrows(EmployeeNotFoundException.class, () -> service.findById(42L));
    }
}
