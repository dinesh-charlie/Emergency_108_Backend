package com.example.__emergency.repository;

import com.example.__emergency.model.EmergencyCall;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

// @Repository =Database layer represented.
@Repository

// JpaRepository = SQL CRUD operations occurred
// <EmergencyCall, Integer> = which Model, which ID type
public interface EmergencyRepository extends JpaRepository<EmergencyCall, Integer> {

    // Java 8 Feature: Spring Data name to SQL write

    // call_status = PENDING all return
    List<EmergencyCall> findByCallStatus(EmergencyCall.CallStatus callStatus);

    // phone number to search.
    List<EmergencyCall> findByCallerPhone(String phone);

}