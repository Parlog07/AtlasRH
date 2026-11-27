package com.atlasrh.service;

import com.atlasrh.dto.request.LeaveRequestCreateDTO;
import com.atlasrh.dto.response.LeaveRequestResponseDTO;
import com.atlasrh.entity.*;
import com.atlasrh.entity.enums.LeaveStatus;
import com.atlasrh.exception.BusinessException;
import com.atlasrh.mapper.LeaveRequestMapper;
import com.atlasrh.repository.*;
import com.atlasrh.impl.EmployeeLeaveServiceImpl;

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
class EmployeeLeaveServiceImplTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private LeaveTypeRepository leaveTypeRepository;

    @Mock
    private LeaveRequestMapper leaveRequestMapper;

    @InjectMocks
    private EmployeeLeaveServiceImpl leaveService;

    private Employee employee;
    private LeaveType leaveType;
    private LeaveRequestCreateDTO dto;

    @BeforeEach
    void setUp() {
        employee = Employee.builder()
                .id(1L)
                .build();

        leaveType = LeaveType.builder()
                .id(1L)
                .name("Congé annuel")
                .defaultDaysPerYear(20)
                .build();

        dto = new LeaveRequestCreateDTO();
        dto.setLeaveTypeId(1L);
        dto.setStartDate(LocalDate.of(2026, 12, 7));
        dto.setEndDate(LocalDate.of(2026, 12, 13));
        dto.setReason("Vacation");
    }

    private void mockEmployeeAndLeaveType() {
        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(leaveTypeRepository.findById(1L))
                .thenReturn(Optional.of(leaveType));
    }

    @Test
    void shouldCreateLeaveRequestSuccessfully() {
        mockEmployeeAndLeaveType();

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(leaveRequestMapper.toResponseDTO(any(LeaveRequest.class)))
                .thenReturn(new LeaveRequestResponseDTO());

        assertNotNull(leaveService.createLeaveRequest(1L, dto));

        verify(leaveRequestRepository).save(argThat(request ->
                request.getBusinessDaysCount() == 5
                        && request.getStatus() == LeaveStatus.EN_ATTENTE
        ));
    }

    @Test
    void shouldRejectInsufficientBalance() {
        mockEmployeeAndLeaveType();

        when(leaveRequestRepository
                .countApprovedDaysByYearAndType(1L, 1L, 2026))
                .thenReturn(18);

        assertThrows(BusinessException.class,
                () -> leaveService.createLeaveRequest(1L, dto));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectOverlappingRequest() {
        mockEmployeeAndLeaveType();

        when(leaveRequestRepository.hasOverlappingRequests(
                1L, dto.getStartDate(), dto.getEndDate()))
                .thenReturn(true);

        assertThrows(BusinessException.class,
                () -> leaveService.createLeaveRequest(1L, dto));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void shouldRejectInvalidDates() {
        mockEmployeeAndLeaveType();

        dto.setEndDate(dto.getStartDate().minusDays(1));

        assertThrows(BusinessException.class,
                () -> leaveService.createLeaveRequest(1L, dto));
    }

    @Test
    void shouldCancelPendingRequest() {
        LeaveRequest request = LeaveRequest.builder()
                .id(1L)
                .employee(employee)
                .status(LeaveStatus.EN_ATTENTE)
                .build();

        when(leaveRequestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        when(leaveRequestRepository.save(request))
                .thenReturn(request);

        leaveService.cancelLeaveRequest(1L, 1L);

        assertEquals(LeaveStatus.ANNULEE, request.getStatus());

        verify(leaveRequestRepository).save(request);
    }

    @Test
    void shouldRejectCancellationOfApprovedRequest() {
        LeaveRequest request = LeaveRequest.builder()
                .id(1L)
                .employee(employee)
                .status(LeaveStatus.APPROUVEE)
                .build();

        when(leaveRequestRepository.findById(1L))
                .thenReturn(Optional.of(request));

        assertThrows(BusinessException.class,
                () -> leaveService.cancelLeaveRequest(1L, 1L));

        verify(leaveRequestRepository, never()).save(any());
    }
}