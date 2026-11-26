package com.invex.employees.persistence;

import com.invex.employees.domain.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, String> {
    String FULL_NAME = "concat(e.firstName, "
            + "case when e.middleName is null or e.middleName = '' then '' else concat(' ', e.middleName) end, "
            + "' ', e.paternalSurname, "
            + "case when e.maternalSurname is null or e.maternalSurname = '' then '' "
            + "else concat(' ', e.maternalSurname) end)";
    String NAME_MATCH = "lower(" + FULL_NAME + ") like lower(concat('%', :name, '%'))";

    @Query(value = "select e from Employee e where " + NAME_MATCH,
            countQuery = "select count(e) from Employee e where " + NAME_MATCH)
    Page<Employee> searchByName(@Param("name") String name, Pageable pageable);
}
