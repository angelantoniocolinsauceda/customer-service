package com.invex.employees;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.invex.employees.domain.EmployeeConstraints;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.exception.ApiError;
import com.invex.employees.persistence.EmployeeRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeValidationIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired EmployeeRepository repository;

    @BeforeEach
    void clean() { repository.deleteAll(); }

    @ParameterizedTest(name = "POST rejects {0} = {1}")
    @MethodSource("invalidCreateFields")
    void rejectsEachInvalidCreateField(String field, Object value) throws Exception {
        Map<String, Object> employee = validEmployee();
        if (value == null) employee.remove(field);
        else employee.put(field, value);

        String errorBody = mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(employee)))
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString();
        ApiError error = mapper.readValue(errorBody, ApiError.class);
        assertEquals(400, error.status());
        assertTrue(error.details().stream().anyMatch(detail -> detail.contains(field)));
        assertEquals(0, repository.count());
    }

    static Stream<Arguments> invalidCreateFields() {
        return Stream.of(
                Arguments.of("firstName", null), Arguments.of("firstName", " "),
                Arguments.of("firstName", "A".repeat(EmployeeConstraints.MAX_NAME_LENGTH + 1)),
                Arguments.of("middleName", "A".repeat(EmployeeConstraints.MAX_NAME_LENGTH + 1)),
                Arguments.of("paternalSurname", null), Arguments.of("paternalSurname", " "),
                Arguments.of("paternalSurname", "A".repeat(EmployeeConstraints.MAX_NAME_LENGTH + 1)),
                Arguments.of("maternalSurname", "A".repeat(EmployeeConstraints.MAX_NAME_LENGTH + 1)),
                Arguments.of("age", null), Arguments.of("age", -1), Arguments.of("age", 121),
                Arguments.of("sex", null), Arguments.of("sex", " "),
                Arguments.of("sex", "X".repeat(EmployeeConstraints.MAX_SEX_LENGTH + 1)),
                Arguments.of("birthDate", null), Arguments.of("birthDate", futureDate()),
                Arguments.of("position", null), Arguments.of("position", " "),
                Arguments.of("position", "X".repeat(EmployeeConstraints.MAX_POSITION_LENGTH + 1)),
                Arguments.of("active", null));
    }

    @ParameterizedTest(name = "PUT rejects {0} = {1}")
    @MethodSource("invalidUpdateFields")
    void rejectsEachInvalidUpdateField(String field, Object value) throws Exception {
        String created = mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(validEmployee())))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = mapper.readValue(created, EmployeeResponse[].class)[0].id();

        String errorBody = mvc.perform(put("/employees/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of(field, value))))
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString();
        ApiError error = mapper.readValue(errorBody, ApiError.class);
        assertTrue(error.details().stream().anyMatch(detail -> detail.contains(field)));
        assertEquals("Engineer", repository.findById(id).orElseThrow().getPosition());
    }

    static Stream<Arguments> invalidUpdateFields() {
        return Stream.of(
                Arguments.of("firstName", " "),
                Arguments.of("firstName", "A".repeat(EmployeeConstraints.MAX_NAME_LENGTH + 1)),
                Arguments.of("middleName", "A".repeat(EmployeeConstraints.MAX_NAME_LENGTH + 1)),
                Arguments.of("paternalSurname", " "),
                Arguments.of("paternalSurname", "A".repeat(EmployeeConstraints.MAX_NAME_LENGTH + 1)),
                Arguments.of("maternalSurname", "A".repeat(EmployeeConstraints.MAX_NAME_LENGTH + 1)),
                Arguments.of("age", -1), Arguments.of("age", 121),
                Arguments.of("sex", " "),
                Arguments.of("sex", "X".repeat(EmployeeConstraints.MAX_SEX_LENGTH + 1)),
                Arguments.of("birthDate", futureDate()),
                Arguments.of("position", " "),
                Arguments.of("position", "X".repeat(EmployeeConstraints.MAX_POSITION_LENGTH + 1)));
    }

    @Test
    void rejectsMalformedDatesForCreateAndUpdate() throws Exception {
        Map<String, Object> employee = validEmployee();
        employee.put("birthDate", "1996-01-01");
        String createErrorBody = mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(employee)))
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString();
        assertTrue(mapper.readValue(createErrorBody, ApiError.class).details().get(0).contains("dd-MM-yyyy"));

        String updateErrorBody = mvc.perform(put("/employees/550e8400-e29b-41d4-a716-446655440001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("birthDate", "1996-01-01"))))
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString();
        assertTrue(mapper.readValue(updateErrorBody, ApiError.class).details().get(0).contains("dd-MM-yyyy"));
    }

    @Test
    void acceptsValuesExactlyAtDeclaredLimits() throws Exception {
        Map<String, Object> employee = validEmployee();
        employee.put("firstName", "A".repeat(EmployeeConstraints.MAX_NAME_LENGTH));
        employee.put("middleName", "B".repeat(EmployeeConstraints.MAX_NAME_LENGTH));
        employee.put("paternalSurname", "C".repeat(EmployeeConstraints.MAX_NAME_LENGTH));
        employee.put("maternalSurname", "D".repeat(EmployeeConstraints.MAX_NAME_LENGTH));
        employee.put("age", EmployeeConstraints.MAX_AGE);
        employee.put("sex", "X".repeat(EmployeeConstraints.MAX_SEX_LENGTH));
        employee.put("birthDate", LocalDate.now().minusYears(EmployeeConstraints.MAX_AGE)
                .format(DateTimeFormatter.ofPattern(EmployeeConstraints.BIRTH_DATE_PATTERN)));
        employee.put("position", "P".repeat(EmployeeConstraints.MAX_POSITION_LENGTH));
        employee.put("active", false);

        String body = mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(employee)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        EmployeeResponse created = mapper.readValue(body, EmployeeResponse[].class)[0];
        assertEquals("A".repeat(EmployeeConstraints.MAX_NAME_LENGTH), created.firstName());
        assertEquals(false, created.active());
        assertEquals(1, repository.count());
    }

    @Test
    void acceptsBatchAtMaximumSize() throws Exception {
        String batch = mapper.writeValueAsString(
                Collections.nCopies(EmployeeConstraints.MAX_BATCH_SIZE, validEmployee()));

        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(batch))
                .andExpect(status().isCreated());
        assertEquals(EmployeeConstraints.MAX_BATCH_SIZE, repository.count());
    }

    private static String futureDate() {
        return LocalDate.now().plusDays(1)
                .format(DateTimeFormatter.ofPattern(EmployeeConstraints.BIRTH_DATE_PATTERN));
    }

    private static Map<String, Object> validEmployee() {
        Map<String, Object> employee = new HashMap<>();
        employee.put("firstName", "Ana");
        employee.put("middleName", "Maria");
        employee.put("paternalSurname", "Garcia");
        employee.put("maternalSurname", "Lopez");
        employee.put("age", 30);
        employee.put("sex", "FEMALE");
        employee.put("birthDate", "01-01-1996");
        employee.put("position", "Engineer");
        employee.put("active", true);
        return employee;
    }
}
