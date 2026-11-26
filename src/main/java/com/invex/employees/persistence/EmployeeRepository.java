package com.invex.employees.persistence;

import com.invex.employees.domain.Employee;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, String> {
    @Query("select e from Employee e where lower(concat(e.firstName, ' ', coalesce(e.middleName, ''), ' ', e.paternalSurname, ' ', coalesce(e.maternalSurname, ''))) like lower(concat('%', :name, '%')) order by e.id")
    List<Employee> searchByName(@Param("name") String name);
}
