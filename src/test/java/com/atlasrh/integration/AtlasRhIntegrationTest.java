package com.atlasrh.integration;

import com.atlasrh.dto.request.DepartmentRequestDTO;
import com.atlasrh.dto.response.DepartmentResponseDTO;
import com.atlasrh.repository.DepartmentRepository;
import com.atlasrh.DepartmentService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AtlasRhIntegrationTest {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    void contextLoads() {
        assertNotNull(departmentService);
        assertNotNull(departmentRepository);
    }

    @Test
    void shouldCreateAndRetrieveDepartment() {
        DepartmentRequestDTO dto =
                new DepartmentRequestDTO();

        dto.setName("Integration Test Department");
        dto.setDescription("Testing integration");

        DepartmentResponseDTO created =
                departmentService.createDepartment(dto);

        assertNotNull(created);
        assertNotNull(created.getId());

        DepartmentResponseDTO retrieved =
                departmentService.getDepartmentById(
                        created.getId());

        assertEquals(created.getId(), retrieved.getId());
        assertEquals(dto.getName(), retrieved.getName());

        assertTrue(departmentRepository
                .existsById(created.getId()));
    }
}