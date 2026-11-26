package com.invex.customers.employee.mapper;

import com.invex.customers.employee.domain.Employee;
import com.invex.customers.employee.dto.EmployeeRequest;
import com.invex.customers.employee.dto.EmployeeResponse;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {
    public Employee toEntity(EmployeeRequest request) {
        return Employee.builder()
                .firstName(request.firstName())
                .middleName(request.middleName())
                .paternalSurname(request.paternalSurname())
                .maternalSurname(request.maternalSurname())
                .age(request.age())
                .sex(request.sex())
                .birthDate(request.birthDate())
                .position(request.position())
                .active(request.active())
                .build();
    }

    public EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(employee.getId(), employee.getFirstName(), employee.getMiddleName(),
                employee.getPaternalSurname(), employee.getMaternalSurname(), employee.getAge(),
                employee.getSex(), employee.getBirthDate(), employee.getPosition(),
                employee.getCreatedAt(), employee.getActive());
    }
}
