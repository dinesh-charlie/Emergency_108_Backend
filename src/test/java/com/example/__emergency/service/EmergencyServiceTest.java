package com.example.__emergency.service;

import com.example.__emergency.model.EmergencyCall;
import com.example.__emergency.repository.EmergencyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmergencyService Tests")
class EmergencyServiceTest {

    @Mock
    private EmergencyRepository emergencyRepository;

    @InjectMocks
    private EmergencyService emergencyService;

    private EmergencyCall emergencyCall;

    @BeforeEach
    void setUp() {
        emergencyCall = new EmergencyCall();
        emergencyCall.setId(1);
        emergencyCall.setCallerName("Test Caller");
        emergencyCall.setCallerPhone("1234567890");
        emergencyCall.setEmergencyType(EmergencyCall.EmergencyType.CARDIAC);
        emergencyCall.setLatitude(28.6139);
        emergencyCall.setLongitude(77.2090);
        emergencyCall.setAddress("Test Address");
        emergencyCall.setCallStatus(EmergencyCall.CallStatus.PENDING);
    }

    @Test
    @DisplayName("Should create a new emergency call")
    void testCreateCall() {
        // Arrange
        when(emergencyRepository.save(any(EmergencyCall.class))).thenReturn(emergencyCall);

        // Act
        EmergencyCall result = emergencyService.createCall(emergencyCall);

        // Assert
        assertNotNull(result);
        assertEquals(EmergencyCall.CallStatus.PENDING, result.getCallStatus());
        assertNotNull(result.getCalledAt());
        verify(emergencyRepository, times(1)).save(emergencyCall);
    }

    @Test
    @DisplayName("Should get all non-cancelled calls")
    void testGetAllCalls() {
        // Arrange
        EmergencyCall call2 = new EmergencyCall();
        call2.setId(2);
        call2.setCallerName("Another Caller");
        call2.setCallStatus(EmergencyCall.CallStatus.DISPATCHED);

        EmergencyCall call3 = new EmergencyCall();
        call3.setId(3);
        call3.setCallerName("Cancelled Caller");
        call3.setCallStatus(EmergencyCall.CallStatus.CANCELLED);

        when(emergencyRepository.findAll()).thenReturn(Arrays.asList(emergencyCall, call2, call3));

        // Act
        List<EmergencyCall> result = emergencyService.getAllCalls();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertFalse(result.stream().anyMatch(c -> c.getCallStatus() == EmergencyCall.CallStatus.CANCELLED));
        verify(emergencyRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no calls exist")
    void testGetAllCallsEmpty() {
        // Arrange
        when(emergencyRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<EmergencyCall> result = emergencyService.getAllCalls();

        // Assert
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(emergencyRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get call by id")
    void testGetCallById() {
        // Arrange
        when(emergencyRepository.findById(1)).thenReturn(Optional.of(emergencyCall));

        // Act
        Optional<EmergencyCall> result = emergencyService.getCallById(1);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(emergencyCall.getId(), result.get().getId());
        verify(emergencyRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Should return empty optional when call not found")
    void testGetCallByIdNotFound() {
        // Arrange
        when(emergencyRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        Optional<EmergencyCall> result = emergencyService.getCallById(999);

        // Assert
        assertTrue(result.isEmpty());
        verify(emergencyRepository, times(1)).findById(999);
    }

    @Test
    @DisplayName("Should get all pending calls")
    void testGetPendingCalls() {
        // Arrange
        EmergencyCall call2 = new EmergencyCall();
        call2.setId(2);
        call2.setCallStatus(EmergencyCall.CallStatus.PENDING);

        when(emergencyRepository.findByCallStatus(EmergencyCall.CallStatus.PENDING))
                .thenReturn(Arrays.asList(emergencyCall, call2));

        // Act
        List<EmergencyCall> result = emergencyService.getPendingCalls();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(c -> c.getCallStatus() == EmergencyCall.CallStatus.PENDING));
        verify(emergencyRepository, times(1)).findByCallStatus(EmergencyCall.CallStatus.PENDING);
    }

    @Test
    @DisplayName("Should return empty list when no pending calls exist")
    void testGetPendingCallsEmpty() {
        // Arrange
        when(emergencyRepository.findByCallStatus(EmergencyCall.CallStatus.PENDING))
                .thenReturn(Arrays.asList());

        // Act
        List<EmergencyCall> result = emergencyService.getPendingCalls();

        // Assert
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(emergencyRepository, times(1)).findByCallStatus(EmergencyCall.CallStatus.PENDING);
    }

    @Test
    @DisplayName("Should dispatch a call successfully")
    void testDispatchCall() {
        // Arrange
        emergencyCall.setCallStatus(EmergencyCall.CallStatus.PENDING);
        when(emergencyRepository.findById(1)).thenReturn(Optional.of(emergencyCall));
        when(emergencyRepository.save(any(EmergencyCall.class))).thenReturn(emergencyCall);

        // Act
        EmergencyCall result = emergencyService.dispatchCall(1);

        // Assert
        assertNotNull(result);
        assertEquals(EmergencyCall.CallStatus.DISPATCHED, result.getCallStatus());
        assertNotNull(result.getDispatchedAt());
        verify(emergencyRepository, times(1)).findById(1);
        verify(emergencyRepository, times(1)).save(emergencyCall);
    }

    @Test
    @DisplayName("Should throw exception when dispatching non-existent call")
    void testDispatchCallNotFound() {
        // Arrange
        when(emergencyRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> emergencyService.dispatchCall(999));
        verify(emergencyRepository, times(1)).findById(999);
        verify(emergencyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should complete a call successfully")
    void testCompleteCall() {
        // Arrange
        emergencyCall.setCallStatus(EmergencyCall.CallStatus.DISPATCHED);
        when(emergencyRepository.findById(1)).thenReturn(Optional.of(emergencyCall));
        when(emergencyRepository.save(any(EmergencyCall.class))).thenReturn(emergencyCall);

        // Act
        EmergencyCall result = emergencyService.completeCall(1);

        // Assert
        assertNotNull(result);
        assertEquals(EmergencyCall.CallStatus.COMPLETED, result.getCallStatus());
        verify(emergencyRepository, times(1)).findById(1);
        verify(emergencyRepository, times(1)).save(emergencyCall);
    }

    @Test
    @DisplayName("Should throw exception when completing non-existent call")
    void testCompleteCallNotFound() {
        // Arrange
        when(emergencyRepository.findById(999)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> emergencyService.completeCall(999));
        verify(emergencyRepository, times(1)).findById(999);
        verify(emergencyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should handle all emergency types in createCall")
    void testCreateCallWithAllEmergencyTypes() {
        // Arrange & Act & Assert
        for (EmergencyCall.EmergencyType type : EmergencyCall.EmergencyType.values()) {
            EmergencyCall call = new EmergencyCall();
            call.setEmergencyType(type);
            when(emergencyRepository.save(any(EmergencyCall.class))).thenReturn(call);

            EmergencyCall result = emergencyService.createCall(call);
            assertEquals(type, result.getEmergencyType());
        }
    }
}
