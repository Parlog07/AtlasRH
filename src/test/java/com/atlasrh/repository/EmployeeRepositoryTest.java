package com.atlasrh.repository;

import com.atlasrh.entity.Department;
import com.atlasrh.entity.Employee;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    private Employee employee;
    private Department department;

    @BeforeEach
    void setUp() {
        department = departmentRepository.save(
                Department.builder()
                        .name("IT-TEST")
                        .build()
        );

        employee = employeeRepository.save(
                Employee.builder()
                        .matricule("TEST001")
                        .firstName("Karim")
                        .lastName("Tazi")
                        .email("karim@test.com")
                        .position("Developer")
                        .hireDate(LocalDate.of(2024, 1, 1))
                        .department(department)
                        .build()
        );
    }

    @Test
    void shouldFindEmployeeById() {
        assertTrue(employeeRepository
                .findById(employee.getId()).isPresent());
    }

    @Test
    void shouldCheckExistingMatricule() {
        assertTrue(employeeRepository
                .existsByMatricule("TEST001"));

        assertFalse(employeeRepository
                .existsByMatricule("UNKNOWN"));
    }

    @Test
    void shouldCheckExistingEmail() {
        assertTrue(employeeRepository
                .existsByEmail("karim@test.com"));

        assertFalse(employeeRepository
                .existsByEmail("unknown@test.com"));
    }

    @Test
    void shouldFindEmployeesByDepartment() {
        Page<Employee> result =
                employeeRepository.findByDepartmentId(
                        department.getId(),
                        PageRequest.of(0, 10)
                );

        assertEquals(1, result.getTotalElements());
        assertEquals("Karim",
                result.getContent().get(0).getFirstName());
    }

    @Test
    void shouldSearchEmployeeByName() {
        Page<Employee> result = employeeRepository
                .findByLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCase(
                        "karim",
                        "karim",
                        PageRequest.of(0, 10)
                );

        assertFalse(result.isEmpty());
    }
}