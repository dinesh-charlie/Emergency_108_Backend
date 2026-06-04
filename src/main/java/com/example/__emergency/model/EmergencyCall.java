package com.example.__emergency.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "emergency_calls")
public class EmergencyCall {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String callerName;
    private String callerPhone;

    @Enumerated(EnumType.STRING)
    private EmergencyType emergencyType;

    private Double latitude;
    private Double longitude;
    private String address;

    @Enumerated(EnumType.STRING)
    private CallStatus callStatus = CallStatus.PENDING;

    private LocalDateTime calledAt = LocalDateTime.now();
    private LocalDateTime dispatchedAt;

    public enum EmergencyType {
        CARDIAC, ACCIDENT, FIRE, OTHER
    }

    public enum CallStatus {
        PENDING, DISPATCHED, ARRIVED, COMPLETED, CANCELLED
    }
}