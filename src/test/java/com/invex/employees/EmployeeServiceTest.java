package com.invex.employees;

import com.invex.employees.domain.Employee;
import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeePageResponse;
import com.invex.employees.dto.EmployeeUpdateRequest;
import com.invex.employees.exception.EmployeeNotFoundException;
import com.invex.employees.exception.InvalidEmployeeRequestException;
import com.invex.employees.mapper.EmployeeMapper;
import com.invex.employees.persistence.EmployeeRepository;
import com.invex.employees.service.EmployeeService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    private static final String EMPLOYEE_ID = "550e8400-e29b-41d4-a716-446655440007";
    private static final String MISSING_ID = "550e8400-e29b-41d4-a716-446655440042";
    @Mock EmployeeRepository repository;
    private EmployeeService service;

    @BeforeEach
    void setUp() {
        service = new EmployeeService(repository, new EmployeeMapper());
    }

    @Test
    void createMapsEachRequestAndPersistsTheBatchOnce() {
        EmployeeRequest ana = request("Ana", "Engineer");
        EmployeeRequest luis = request("Luis", "Manager");
        when(repository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));

        List<EmployeeResponse> created = service.create(List.of(ana, luis));

        assertEquals(List.of("Ana", "Luis"), created.stream().map(EmployeeResponse::firstName).toList());
        assertEquals(List.of("Engineer", "Manager"), created.stream().map(EmployeeResponse::position).toList());
        verify(repository).saveAll(anyList());
    }

    @Test
    void findAllReturnsRepositoryRowsInRequestedOrder() {
        Employee ana = new EmployeeMapper().toEntity(request("Ana", "Engineer"));
        Employee luis = new EmployeeMapper().toEntity(request("Luis", "Manager"));
        PageRequest pageable = PageRequest.of(0, 20, Sort.by("id"));
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(ana, luis), pageable, 2));

        EmployeePageResponse result = service.findAll(0, 20);

        assertEquals(List.of("Ana", "Luis"), result.content().stream().map(EmployeeResponse::firstName).toList());
        assertEquals(2, result.totalElements());
        verify(repository).findAll(pageable);
    }

    @Test
    void findByIdMapsTheStoredEmployee() {
        Employee employee = new EmployeeMapper().toEntity(request("Ana", "Engineer"));
        when(repository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));

        EmployeeResponse result = service.findById(EMPLOYEE_ID);

        assertEquals("Ana", result.firstName());
        assertEquals("Engineer", result.position());
        verify(repository).findById(EMPLOYEE_ID);
    }

    @Test
    void updateChangesOnlySuppliedFields() {
        Employee employee = new EmployeeMapper().toEntity(request("Ana", "Engineer"));
        when(repository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
        when(repository.save(employee)).thenReturn(employee);
        EmployeeUpdateRequest update = new EmployeeUpdateRequest(null, null, null, null, null,
                null, null, "Manager", false);

        EmployeeResponse result = service.update(EMPLOYEE_ID, update);

        assertEquals("Ana", result.firstName());
        assertEquals("Garcia", result.paternalSurname());
        assertEquals("Manager", result.position());
        assertFalse(result.active());
        verify(repository).save(employee);
    }

    @Test
    void searchTrimsNameBeforeQuerying() {
        PageRequest pageable = PageRequest.of(0, 20, Sort.by("id"));
        when(repository.searchByName("ana", pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 0));

        assertTrue(service.search("  ana  ", 0, 20).content().isEmpty());

        verify(repository).searchByName("ana", pageable);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void blankSearchNeverQueriesRepository(String name) {
        assertThrows(InvalidEmployeeRequestException.class, () -> service.search(name, 0, 20));
        verifyNoInteractions(repository);
    }

    @Test
    void searchMapsMatchingRows() {
        Employee employee = new EmployeeMapper().toEntity(request("Ana", "Engineer"));
        PageRequest pageable = PageRequest.of(1, 2, Sort.by("id"));
        when(repository.searchByName("ana", pageable))
                .thenReturn(new PageImpl<>(List.of(employee), pageable, 3));

        EmployeePageResponse result = service.search("ana", 1, 2);

        assertEquals(1, result.content().size());
        assertEquals("Ana", result.content().get(0).firstName());
        assertEquals(3, result.totalElements());
        assertEquals(2, result.totalPages());
    }

    @Test
    void deleteRemovesTheFoundEmployee() {
        Employee employee = new EmployeeMapper().toEntity(request("Ana", "Engineer"));
        when(repository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));

        service.delete(EMPLOYEE_ID);

        verify(repository).delete(employee);
    }

    @Test
    void missingEmployeeCannotBeUpdatedOrDeleted() {
        when(repository.findById(MISSING_ID)).thenReturn(Optional.empty());
        EmployeeUpdateRequest update = new EmployeeUpdateRequest(null, null, null, null, null,
                null, null, "Manager", null);

        assertThrows(EmployeeNotFoundException.class, () -> service.update(MISSING_ID, update));
        assertThrows(EmployeeNotFoundException.class, () -> service.delete(MISSING_ID));
        verify(repository, never()).save(any(Employee.class));
    }

    private EmployeeRequest request(String firstName, String position) {
        return new EmployeeRequest(firstName, null, "Garcia", null, 30, "FEMALE",
                LocalDate.of(1996, 1, 1), position, true);
    }
}
