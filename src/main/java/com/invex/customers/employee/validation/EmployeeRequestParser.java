package com.invex.customers.employee.validation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.invex.customers.employee.dto.EmployeeRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class EmployeeRequestParser {
    private static final int MAX_BATCH_SIZE = 100;
    private final ObjectMapper mapper;
    private final Validator validator;

    public EmployeeRequestParser(ObjectMapper mapper, Validator validator) {
        this.mapper = mapper;
        this.validator = validator;
    }

    public List<EmployeeRequest> parse(JsonNode body) {
        List<EmployeeRequest> requests = new ArrayList<>();
        if (body.isObject()) {
            requests.add(parseOne(body));
        } else if (body.isArray()) {
            if (body.isEmpty() || body.size() > MAX_BATCH_SIZE) {
                throw badRequest("batch size must be between 1 and 100");
            }
            body.forEach(node -> requests.add(parseOne(node)));
        } else {
            throw badRequest("expected an employee object or array");
        }
        return requests;
    }

    private EmployeeRequest parseOne(JsonNode node) {
        if (!node.isObject()) throw badRequest("each employee must be an object");
        try {
            EmployeeRequest request = mapper.treeToValue(node, EmployeeRequest.class);
            String errors = validator.validate(request).stream()
                    .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                    .distinct().sorted().collect(Collectors.joining("; "));
            if (!errors.isEmpty()) throw badRequest(errors);
            return request;
        } catch (JsonProcessingException exception) {
            throw badRequest("invalid employee data; birthDate must use dd-MM-yyyy");
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
