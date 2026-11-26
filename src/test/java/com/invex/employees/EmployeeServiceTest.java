package com.invex.employees;

import com.invex.employees.domain.Employee;
import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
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
        when(repository.findAll(org.springframework.data.domain.Sort.by("id")))
                .thenReturn(List.of(ana, luis));

        List<EmployeeResponse> result = service.findAll();

        assertEquals(List.of("Ana", "Luis"), result.stream().map(EmployeeResponse::firstName).toList());
        verify(repository).findAll(org.springframework.data.domain.Sort.by("id"));
    }

    @Test
    void findByIdMapsTheStoredEmployee() {
        Employee employee = new EmployeeMapper().toEntity(request("Ana", "Engineer"));
        when(repository.findById(7L)).thenReturn(Optional.of(employee));

        EmployeeResponse result = service.findById(7L);

        assertEquals("Ana", result.firstName());
        assertEquals("Engineer", result.position());
        verify(repository).findById(7L);
    }

    @Test
    void updateChangesOnlySuppliedFields() {
        Employee employee = new EmployeeMapper().toEntity(request("Ana", "Engineer"));
        when(repository.findById(7L)).thenReturn(Optional.of(employee));
        when(repository.save(employee)).thenReturn(employee);
        EmployeeUpdateRequest update = new EmployeeUpdateRequest(null, null, null, null, null,
                null, null, "Manager", false);

        EmployeeResponse result = service.update(7L, update);

        assertEquals("Ana", result.firstName());
        assertEquals("Garcia", result.paternalSurname());
        assertEquals("Manager", result.position());
        assertFalse(result.active());
        verify(repository).save(employee);
    }

    @Test
    void searchTrimsNameBeforeQuerying() {
        when(repository.searchByName("ana")).thenReturn(List.of());

        assertTrue(service.search("  ana  ").isEmpty());

        verify(repository).searchByName("ana");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void blankSearchNeverQueriesRepository(String name) {
        assertThrows(InvalidEmployeeRequestException.class, () -> service.search(name));
        verifyNoInteractions(repository);
    }

    @Test
    void searchMapsMatchingRows() {
        Employee employee = new EmployeeMapper().toEntity(request("Ana", "Engineer"));
        when(repository.searchByName("ana")).thenReturn(List.of(employee));

        List<EmployeeResponse> result = service.search("ana");

        assertEquals(1, result.size());
        assertEquals("Ana", result.get(0).firstName());
    }

    @Test
    void deleteRemovesTheFoundEmployee() {
        Employee employee = new EmployeeMapper().toEntity(request("Ana", "Engineer"));
        when(repository.findById(7L)).thenReturn(Optional.of(employee));

        service.delete(7L);

        verify(repository).delete(employee);
    }

    @Test
    void missingEmployeeCannotBeUpdatedOrDeleted() {
        when(repository.findById(42L)).thenReturn(Optional.empty());
        EmployeeUpdateRequest update = new EmployeeUpdateRequest(null, null, null, null, null,
                null, null, "Manager", null);

        assertThrows(EmployeeNotFoundException.class, () -> service.update(42L, update));
        assertThrows(EmployeeNotFoundException.class, () -> service.delete(42L));
        verify(repository, never()).save(any(Employee.class));
    }

    private EmployeeRequest request(String firstName, String position) {
        return new EmployeeRequest(firstName, null, "Garcia", null, 30, "FEMALE",
                LocalDate.of(1996, 1, 1), position, true);
    }
}
