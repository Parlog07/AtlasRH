package com.atlasrh.service;

import com.atlasrh.dto.request.DepartmentRequestDTO;
import com.atlasrh.dto.response.DepartmentResponseDTO;
import com.atlasrh.entity.Department;
import com.atlasrh.entity.Employee;
import com.atlasrh.exception.BusinessException;
import com.atlasrh.exception.ResourceNotFoundException;
import com.atlasrh.mapper.DepartmentMapper;
import com.atlasrh.repository.DepartmentRepository;
import com.atlasrh.impl.DepartmentServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceImplTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private DepartmentMapper departmentMapper;

    @InjectMocks
    private DepartmentServiceImpl departmentService;

    private Department department;
    private DepartmentRequestDTO dto;

    @BeforeEach
    void setUp() {
        department = Department.builder()
                .id(1L)
                .name("IT")
                .build();

        dto = new DepartmentRequestDTO();
        dto.setName("IT");
        dto.setDescription("Information Technology");
    }

    @Test
    void shouldCreateDepartmentSuccessfully() {
        when(departmentMapper.toEntity(dto))
                .thenReturn(department);

        when(departmentRepository.save(department))
                .thenReturn(department);

        DepartmentResponseDTO response =
                new DepartmentResponseDTO();

        response.setId(1L);
        response.setName("IT");

        when(departmentMapper.toResponseDTO(department))
                .thenReturn(response);

        DepartmentResponseDTO result =
                departmentService.createDepartment(dto);

        assertNotNull(result);
        assertEquals("IT", result.getName());

        verify(departmentRepository).save(department);
    }

    @Test
    void shouldRejectDuplicateDepartmentName() {
        when(departmentRepository.existsByNameIgnoreCase("IT"))
                .thenReturn(true);

        assertThrows(BusinessException.class,
                () -> departmentService.createDepartment(dto));

        verify(departmentRepository, never()).save(any());
    }

    @Test
    void shouldDeleteEmptyDepartment() {
        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        departmentService.deleteDepartment(1L);

        verify(departmentRepository).delete(department);
    }

    @Test
    void shouldRejectDeletionWithEmployees() {
        department.getEmployees().add(new Employee());

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        assertThrows(BusinessException.class,
                () -> departmentService.deleteDepartment(1L));

        verify(departmentRepository, never()).delete(any());
    }

    @Test
    void shouldThrowExceptionWhenDepartmentNotFound() {
        when(departmentRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> departmentService.getDepartmentById(99L));
    }
}