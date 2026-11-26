package com.invex.employees.serialization;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.invex.employees.dto.EmployeeCreateRequest;
import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.domain.EmployeeConstraints;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeCreateRequestDeserializer extends JsonDeserializer<EmployeeCreateRequest> {
    @Override
    public EmployeeCreateRequest deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        if (parser.currentToken() == JsonToken.START_OBJECT) {
            EmployeeRequest employee = parser.getCodec().readValue(parser, EmployeeRequest.class);
            return new EmployeeCreateRequest(List.of(employee), true);
        }
        if (parser.currentToken() != JsonToken.START_ARRAY) {
            throw JsonMappingException.from(parser, "expected an employee object or array");
        }

        List<EmployeeRequest> employees = new ArrayList<>();
        while (parser.nextToken() != JsonToken.END_ARRAY) {
            if (parser.currentToken() != JsonToken.START_OBJECT) {
                throw JsonMappingException.from(parser, "each employee must be an object");
            }
            if (employees.size() == EmployeeConstraints.MAX_BATCH_SIZE) {
                throw JsonMappingException.from(parser, "batch size must be between 1 and "
                        + EmployeeConstraints.MAX_BATCH_SIZE);
            }
            employees.add(parser.getCodec().readValue(parser, EmployeeRequest.class));
        }
        return new EmployeeCreateRequest(employees, false);
    }
}
