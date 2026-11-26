package com.invex.employees;

import com.invex.employees.persistence.EmployeeRepository;
import com.invex.employees.documentation.EmployeeApiExamples;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:seedtest;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
@ActiveProfiles("dev")
class EmployeeSeedDataTest {
    @Autowired EmployeeRepository repository;

    @Test
    void devProfileLoadsUuidSeedEmployees() {
        assertEquals(3, repository.count());
        assertTrue(repository.findById(EmployeeApiExamples.SEEDED_EMPLOYEE_ID).isPresent());
        assertFalse(repository.findById("33333333-3333-4333-8333-333333333333").orElseThrow().getActive());
        repository.findAll().forEach(employee ->
                assertEquals(employee.getId(), UUID.fromString(employee.getId()).toString()));
    }
}
