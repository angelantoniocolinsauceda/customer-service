package com.invex.employees;

import com.invex.employees.persistence.EmployeeRepository;
import com.jayway.jsonpath.JsonPath;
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
    private static final String EMPLOYEE = "{\"firstName\":\"Ana\",\"paternalSurname\":\"Garcia\","
            + "\"age\":30,\"sex\":\"FEMALE\",\"birthDate\":\"01-01-1996\","
            + "\"position\":\"Engineer\",\"active\":true}";

    @Autowired MockMvc mvc;
    @Autowired EmployeeRepository repository;

    @BeforeEach void clean() { repository.deleteAll(); }

    @Test void createsSearchesUpdatesAndDeletesEmployee() throws Exception {
        String response = mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(EMPLOYEE))
                .andExpect(status().isCreated()).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].createdAt").exists()).andReturn().getResponse().getContentAsString();
        String location = "/employees/" + JsonPath.read(response, "$[0].id");
        mvc.perform(get("/employees/search").param("name", "anA"))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content("{\"position\":\"Manager\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.position").value("Manager"))
                .andExpect(jsonPath("$.firstName").value("Ana"));
        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound());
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
                .andExpect(status().isBadRequest());
    }

    @Test void rejectsInvalidDateAndEmptyUpdate() throws Exception {
        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(EMPLOYEE.replace("01-01-1996", "1996-01-01"))).andExpect(status().isBadRequest());
        mvc.perform(put("/employees/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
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
}
