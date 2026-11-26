package com.invex.employees;

import com.invex.employees.persistence.EmployeeRepository;
import com.jayway.jsonpath.JsonPath;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
    private static final String EMPLOYEE = "{\"firstName\":\"Ana\",\"paternalSurname\":\"Garcia\","
            + "\"age\":30,\"sex\":\"FEMALE\",\"birthDate\":\"01-01-1996\","
            + "\"position\":\"Engineer\",\"active\":true}";

    @Autowired MockMvc mvc;
    @Autowired EmployeeRepository repository;

    @BeforeEach void clean() { repository.deleteAll(); }

    @Test void createPersistsEmployeeAndReturnsGeneratedFields() throws Exception {
        String response = create(EMPLOYEE);
        Number id = JsonPath.read(response, "$[0].id");

        mvc.perform(get("/employees/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ana"))
                .andExpect(jsonPath("$.paternalSurname").value("Garcia"))
                .andExpect(jsonPath("$.birthDate").value("01-01-1996"))
                .andExpect(jsonPath("$.createdAt").exists());
        org.junit.jupiter.api.Assertions.assertEquals(1, repository.count());
    }

    @Test void updateChangesOnlyProvidedFieldsAndKeepsCreationTimestamp() throws Exception {
        String response = create(EMPLOYEE);
        Number id = JsonPath.read(response, "$[0].id");
        String createdAt = JsonPath.read(response, "$[0].createdAt");

        mvc.perform(put("/employees/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"position\":\"Manager\",\"active\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value("Manager"))
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.firstName").value("Ana"))
                .andExpect(jsonPath("$.createdAt").value(createdAt));
        mvc.perform(get("/employees/{id}", id))
                .andExpect(jsonPath("$.position").value("Manager"))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test void deleteRemovesEmployeeAndMissingIdsReturnStructured404() throws Exception {
        Number id = JsonPath.read(create(EMPLOYEE), "$[0].id");

        mvc.perform(delete("/employees/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/employees/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.details[0]").value("Employee not found: " + id));
        mvc.perform(delete("/employees/{id}", id)).andExpect(status().isNotFound());
    }

    @Test void searchMatchesNameCaseInsensitivelyAndExcludesOthers() throws Exception {
        create(EMPLOYEE);
        create(EMPLOYEE.replace("Ana", "Luis").replace("Garcia", "Lopez"));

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
                .content("[" + EMPLOYEE + ",{}]"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/employees")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test void createsTypedBatch() throws Exception {
        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content("[" + EMPLOYEE + "," + EMPLOYEE.replace("Ana", "Luis") + "]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[1].firstName").value("Luis"));
    }

    @Test void rejectsEmptyBatch() throws Exception {
        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content("[]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test void rejectsBatchLargerThanLimitWithoutWritingRows() throws Exception {
        String body = IntStream.range(0, 101).mapToObj(index -> EMPLOYEE)
                .collect(Collectors.joining(",", "[", "]"));

        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        org.junit.jupiter.api.Assertions.assertEquals(0, repository.count());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1996-01-01", "32-01-1996"})
    void rejectsInvalidDate(String date) throws Exception {
        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(EMPLOYEE.replace("01-01-1996", date))).andExpect(status().isBadRequest());
    }

    @Test void rejectsEmptyUpdateBeforeLookingUpEmployee() throws Exception {
        mvc.perform(put("/employees/999").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test void rejectsOutOfRangeAgeAndBlankRequiredName() throws Exception {
        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(EMPLOYEE.replace("\"age\":30", "\"age\":121")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(EMPLOYEE.replace("\"firstName\":\"Ana\"", "\"firstName\":\" \"")))
                .andExpect(status().isBadRequest());
        org.junit.jupiter.api.Assertions.assertEquals(0, repository.count());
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

    private String create(String employeeJson) throws Exception {
        return mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(employeeJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(1)))
                .andReturn().getResponse().getContentAsString();
    }
}
