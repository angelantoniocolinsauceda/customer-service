package com.invex.employees;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeePageResponse;
import com.invex.employees.documentation.EmployeeApiExamples;
import com.invex.employees.exception.ApiError;
import com.invex.employees.persistence.EmployeeRepository;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
        String id = created.id();
        assertEquals(id, UUID.fromString(id).toString());

        String body = mvc.perform(get("/employees/{id}", id))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        EmployeeResponse found = mapper.readValue(body, EmployeeResponse.class);
        assertEquals("Ana", found.firstName());
        assertEquals("Garcia", found.paternalSurname());
        assertEquals(LocalDate.of(1996, 1, 1), found.birthDate());
        assertNotNull(found.createdAt());
        assertEquals(1, repository.count());
    }

    @Test void updateChangesOnlyProvidedFieldsAndKeepsCreationTimestamp() throws Exception {
        EmployeeResponse created = create(employee("Ana", "Garcia"));
        String id = created.id();
        String beforeBody = mvc.perform(get("/employees/{id}", id))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        EmployeeResponse before = mapper.readValue(beforeBody, EmployeeResponse.class);

        String updatedBody = mvc.perform(put("/employees/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("position", "Manager", "active", false))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        EmployeeResponse updated = mapper.readValue(updatedBody, EmployeeResponse.class);
        assertEquals("Manager", updated.position());
        assertFalse(updated.active());
        assertEquals("Ana", updated.firstName());
        assertEquals(before.createdAt(), updated.createdAt());
        String persistedBody = mvc.perform(get("/employees/{id}", id))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        EmployeeResponse persisted = mapper.readValue(persistedBody, EmployeeResponse.class);
        assertEquals("Manager", persisted.position());
        assertFalse(persisted.active());
    }

    @Test void deleteRemovesEmployeeAndMissingIdsReturnStructured404() throws Exception {
        String id = create(employee("Ana", "Garcia")).id();

        mvc.perform(delete("/employees/{id}", id)).andExpect(status().isNoContent());
        String errorBody = mvc.perform(get("/employees/{id}", id))
                .andExpect(status().isNotFound())
                .andReturn().getResponse().getContentAsString();
        ApiError error = mapper.readValue(errorBody, ApiError.class);
        assertEquals(404, error.status());
        assertEquals("Employee not found: " + id, error.details().get(0));
        mvc.perform(delete("/employees/{id}", id)).andExpect(status().isNotFound());
    }

    @Test void searchMatchesNameCaseInsensitivelyAndExcludesOthers() throws Exception {
        create(employee("Ana", "Garcia"));
        create(employee("Luis", "Lopez"));

        String matchesBody = mvc.perform(get("/employees/search").param("name", "gArC"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        EmployeePageResponse matches = mapper.readValue(matchesBody, EmployeePageResponse.class);
        assertEquals(1, matches.totalElements());
        assertEquals("Ana", matches.content().get(0).firstName());
        String errorBody = mvc.perform(get("/employees/search").param("name", "   "))
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString();
        assertEquals("name must not be blank", mapper.readValue(errorBody, ApiError.class).details().get(0));
    }

    @Test void listAndSearchReturnBoundedPagesWithStableTotals() throws Exception {
        create(employee("Ana", "Garcia"));
        create(employee("Ana", "Lopez"));
        create(employee("Luis", "Lopez"));

        EmployeePageResponse first = page("/employees", null, 0, 1);
        EmployeePageResponse second = page("/employees", null, 1, 1);
        assertEquals(3, first.totalElements());
        assertEquals(3, first.totalPages());
        assertEquals(1, first.content().size());
        assertNotEquals(first.content().get(0).id(), second.content().get(0).id());

        EmployeePageResponse matches = page("/employees/search", "ana", 0, 1);
        assertEquals(2, matches.totalElements());
        assertEquals(2, matches.totalPages());
        assertEquals(1, matches.content().size());
        assertEquals("Ana", matches.content().get(0).firstName());
        assertEquals(1, page("/employees/search", "Ana Garcia", 0, 20).totalElements());
    }

    @Test void rejectsInvalidPageParameters() throws Exception {
        mvc.perform(get("/employees").param("page", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/employees").param("size", "0")).andExpect(status().isBadRequest());
        mvc.perform(get("/employees").param("size", "101")).andExpect(status().isBadRequest());
        mvc.perform(get("/employees/search").param("name", "ana").param("page", "-1"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/employees/search").param("name", "ana").param("size", "101"))
                .andExpect(status().isBadRequest());
    }

    @Test void invalidBatchIsRejectedAtomically() throws Exception {
        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(List.of(employee("Ana", "Garcia"), Map.of()))))
                .andExpect(status().isBadRequest());
        String listBody = mvc.perform(get("/employees")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertEquals(0, mapper.readValue(listBody, EmployeePageResponse.class).totalElements());
    }

    @Test void createsTypedBatch() throws Exception {
        String body = mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(List.of(
                        employee("Ana", "Garcia"), employee("Luis", "Lopez")))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        EmployeeResponse[] created = mapper.readValue(body, EmployeeResponse[].class);
        assertEquals(2, created.length);
        assertEquals("Luis", created[1].firstName());
        assertNotEquals(created[0].id(), created[1].id());
        assertEquals(created[1].id(), UUID.fromString(created[1].id()).toString());
    }

    @Test void rejectsEmptyBatch() throws Exception {
        String errorBody = mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(List.of())))
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString();
        assertEquals(400, mapper.readValue(errorBody, ApiError.class).status());
    }

    @Test void rejectsBatchLargerThanLimitWithoutWritingRows() throws Exception {
        String body = mapper.writeValueAsString(Collections.nCopies(101, employee("Ana", "Garcia")));

        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        assertEquals(0, repository.count());
    }

    @Test void rejectsEmptyUpdateBeforeLookingUpEmployee() throws Exception {
        mvc.perform(put("/employees/550e8400-e29b-41d4-a716-446655440999").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of())))
                .andExpect(status().isBadRequest());
    }

    @Test void rejectsMalformedUuidPaths() throws Exception {
        mvc.perform(get("/employees/not-a-uuid")).andExpect(status().isBadRequest());
        mvc.perform(put("/employees/not-a-uuid").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("position", "Manager"))))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/employees/not-a-uuid")).andExpect(status().isBadRequest());
    }

    @Test void publishesDocumentedOpenApiContract() throws Exception {
        String body = mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        OpenAPI contract = io.swagger.v3.core.util.Json.mapper().readValue(body, OpenAPI.class);
        assertEquals("List employees", contract.getPaths().get("/employees").getGet().getSummary());
        assertEquals(List.of("page", "size"), contract.getPaths().get("/employees").getGet()
                .getParameters().stream().map(parameter -> parameter.getName()).sorted().toList());
        assertEquals(List.of("name", "page", "size"), contract.getPaths().get("/employees/search").getGet()
                .getParameters().stream().map(parameter -> parameter.getName()).sorted().toList());
        assertEquals("Employees created", contract.getPaths().get("/employees").getPost()
                .getResponses().get("201").getDescription());
        assertEquals("Employee deleted", contract.getPaths().get("/employees/{id}").getDelete()
                .getResponses().get("204").getDescription());
        Object getIdExample = contract.getPaths().get("/employees/{id}").getGet().getParameters().stream()
                .filter(parameter -> "id".equals(parameter.getName())).findFirst().orElseThrow().getExample();
        assertEquals(EmployeeApiExamples.SEEDED_EMPLOYEE_ID, getIdExample);
        Schema<?> birthDate = (Schema<?>) contract.getComponents().getSchemas()
                .get("EmployeeRequest").getProperties().get("birthDate");
        assertEquals("Birth date in dd-MM-yyyy format", birthDate.getDescription());
        Schema<?> id = (Schema<?>) contract.getComponents().getSchemas()
                .get("EmployeeResponse").getProperties().get("id");
        assertEquals("string", id.getType());
    }

    private EmployeeResponse create(EmployeeRequest employee) throws Exception {
        String body = mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(employee)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        EmployeeResponse[] created = mapper.readValue(body, EmployeeResponse[].class);
        assertEquals(1, created.length);
        return created[0];
    }

    private EmployeePageResponse page(String path, String name, int page, int size) throws Exception {
        org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request = get(path)
                .param("page", String.valueOf(page)).param("size", String.valueOf(size));
        if (name != null) request.param("name", name);
        String body = mvc.perform(request).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return mapper.readValue(body, EmployeePageResponse.class);
    }

    private EmployeeRequest employee(String firstName, String paternalSurname) {
        return new EmployeeRequest(firstName, null, paternalSurname, null, 30, "FEMALE",
                LocalDate.of(1996, 1, 1), "Engineer", true);
    }
}
