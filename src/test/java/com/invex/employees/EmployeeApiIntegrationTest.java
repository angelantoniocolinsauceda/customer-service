package com.invex.employees;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.persistence.EmployeeRepository;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired EmployeeRepository repository;

    @BeforeEach void clean() { repository.deleteAll(); }

    @Test void createPersistsEmployeeAndReturnsGeneratedFields() throws Exception {
        EmployeeResponse created = create(employee("Ana", "Garcia"));
        Long id = created.id();

        mvc.perform(get("/employees/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ana"))
                .andExpect(jsonPath("$.paternalSurname").value("Garcia"))
                .andExpect(jsonPath("$.birthDate").value("01-01-1996"))
                .andExpect(jsonPath("$.createdAt").exists());
        org.junit.jupiter.api.Assertions.assertEquals(1, repository.count());
    }

    @Test void updateChangesOnlyProvidedFieldsAndKeepsCreationTimestamp() throws Exception {
        EmployeeResponse created = create(employee("Ana", "Garcia"));
        Long id = created.id();

        String updatedBody = mvc.perform(put("/employees/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("position", "Manager", "active", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value("Manager"))
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.firstName").value("Ana"))
                .andReturn().getResponse().getContentAsString();
        EmployeeResponse updated = mapper.readValue(updatedBody, EmployeeResponse.class);
        org.junit.jupiter.api.Assertions.assertEquals(created.createdAt(), updated.createdAt());
        mvc.perform(get("/employees/{id}", id))
                .andExpect(jsonPath("$.position").value("Manager"))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test void deleteRemovesEmployeeAndMissingIdsReturnStructured404() throws Exception {
        Long id = create(employee("Ana", "Garcia")).id();

        mvc.perform(delete("/employees/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/employees/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.details[0]").value("Employee not found: " + id));
        mvc.perform(delete("/employees/{id}", id)).andExpect(status().isNotFound());
    }

    @Test void searchMatchesNameCaseInsensitivelyAndExcludesOthers() throws Exception {
        create(employee("Ana", "Garcia"));
        create(employee("Luis", "Lopez"));

        mvc.perform(get("/employees/search").param("name", "gArC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName").value("Ana"));
        mvc.perform(get("/employees/search").param("name", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("name must not be blank"));
    }

    @Test void invalidBatchIsRejectedAtomically() throws Exception {
        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(List.of(employee("Ana", "Garcia"), Map.of()))))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/employees")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test void createsTypedBatch() throws Exception {
        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(List.of(
                        employee("Ana", "Garcia"), employee("Luis", "Lopez")))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[1].firstName").value("Luis"));
    }

    @Test void rejectsEmptyBatch() throws Exception {
        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(List.of())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test void rejectsBatchLargerThanLimitWithoutWritingRows() throws Exception {
        String body = mapper.writeValueAsString(Collections.nCopies(101, employee("Ana", "Garcia")));

        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        org.junit.jupiter.api.Assertions.assertEquals(0, repository.count());
    }

    @Test void rejectsEmptyUpdateBeforeLookingUpEmployee() throws Exception {
        mvc.perform(put("/employees/999").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of())))
                .andExpect(status().isBadRequest());
    }

    @Test void publishesDocumentedOpenApiContract() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/employees'].get.summary").value("List employees"))
                .andExpect(jsonPath("$.paths['/employees'].post.responses['201'].description")
                        .value("Employees created"))
                .andExpect(jsonPath("$.paths['/employees/{id}'].delete.responses['204'].description")
                        .value("Employee deleted"))
                .andExpect(jsonPath("$.components.schemas.EmployeeRequest.properties.birthDate.description")
                        .value("Birth date in dd-MM-yyyy format"));
    }

    private EmployeeResponse create(EmployeeRequest employee) throws Exception {
        String body = mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(employee)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(1)))
                .andReturn().getResponse().getContentAsString();
        return mapper.readValue(body, EmployeeResponse[].class)[0];
    }

    private EmployeeRequest employee(String firstName, String paternalSurname) {
        return new EmployeeRequest(firstName, null, paternalSurname, null, 30, "FEMALE",
                LocalDate.of(1996, 1, 1), "Engineer", true);
    }
}
