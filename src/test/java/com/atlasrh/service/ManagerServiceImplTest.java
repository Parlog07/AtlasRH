package com.atlasrh.service;

import com.atlasrh.dto.request.LeaveDecisionRequestDTO;
import com.atlasrh.entity.*;
import com.atlasrh.entity.enums.LeaveStatus;
import com.atlasrh.exception.BusinessException;
import com.atlasrh.mapper.LeaveRequestMapper;
import com.atlasrh.repository.EmployeeRepository;
import com.atlasrh.repository.LeaveRequestRepository;
import com.atlasrh.impl.ManagerServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManagerServiceImplTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private LeaveRequestMapper leaveRequestMapper;

    @InjectMocks
    private ManagerServiceImpl managerService;

    private LeaveRequest request;
    private LeaveDecisionRequestDTO dto;

    @BeforeEach
    void setUp() {
        Employee manager = Employee.builder()
                .id(2L)
                .build();

        Employee employee = Employee.builder()
                .id(1L)
                .manager(manager)
                .build();

        LeaveType leaveType = LeaveType.builder()
                .id(1L)
                .defaultDaysPerYear(20)
                .build();

        request = LeaveRequest.builder()
                .id(1L)
                .employee(employee)
                .leaveType(leaveType)
                .startDate(LocalDate.of(2026, 12, 7))
                .businessDaysCount(5)
                .status(LeaveStatus.EN_ATTENTE)
                .build();

        dto = new LeaveDecisionRequestDTO();
        dto.setManagerId(2L);
        dto.setStatus(LeaveStatus.APPROUVEE);

        when(leaveRequestRepository.findById(1L))
                .thenReturn(Optional.of(request));
    }

    @Test
    void shouldApproveLeaveRequest() {
        when(leaveRequestRepository.save(request))
                .thenReturn(request);

        managerService.processLeaveDecision(1L, dto);

        assertEquals(LeaveStatus.APPROUVEE, request.getStatus());

        verify(leaveRequestRepository).save(request);
    }

    @Test
    void shouldRejectLeaveRequestWithComment() {
        dto.setStatus(LeaveStatus.REFUSEE);
        dto.setComment("Planning conflict");

        when(leaveRequestRepository.save(request))
                .thenReturn(request);

        managerService.processLeaveDecision(1L, dto);

        assertEquals(LeaveStatus.REFUSEE, request.getStatus());
        assertEquals("Planning conflict",
                request.getRejectionComment());
    }

    @Test
    void shouldRejectDecisionWithoutComment() {
        dto.setStatus(LeaveStatus.REFUSEE);

        assertThrows(BusinessException.class,
                () -> managerService.processLeaveDecision(1L, dto));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectUnauthorizedManager() {
        dto.setManagerId(99L);

        assertThrows(BusinessException.class,
                () -> managerService.processLeaveDecision(1L, dto));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectInsufficientBalance() {
        when(leaveRequestRepository
                .countApprovedDaysByYearAndType(1L, 1L, 2026))
                .thenReturn(18);

        assertThrows(BusinessException.class,
                () -> managerService.processLeaveDecision(1L, dto));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectAlreadyProcessedRequest() {
        request.setStatus(LeaveStatus.APPROUVEE);

        assertThrows(BusinessException.class,
                () -> managerService.processLeaveDecision(1L, dto));
    }
}