package com.example.__emergency.Controller;

import com.example.__emergency.model.EmergencyCall;
import com.example.__emergency.service.EmergencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// @RestController =  REST API controller
// HTTP requests handled
@RestController

// @RequestMapping = all API /api/emergency prefix
@RequestMapping("/api/emergency")

// @CrossOrigin = React (3000) → Spring Boot (8080)
@CrossOrigin(origins = "http://localhost:3000")

public class EmergencyController {

    @Autowired
    private EmergencyService emergencyService;

    //  POST /api/emergency/call
    //   new emergency call create
    //    React SOS button press
    @PostMapping("/call")
    public ResponseEntity<EmergencyCall> createCall(@RequestBody EmergencyCall call) {
        EmergencyCall saved = emergencyService.createCall(call);
        return ResponseEntity.ok(saved);
    }


    // 2. GET /api/emergency/calls
    //    take all calls
    //    Dispatcher dashboard
    @GetMapping("/calls")
    public ResponseEntity<List<EmergencyCall>> getAllCalls() {
        List<EmergencyCall> calls = emergencyService.getAllCalls();
        return ResponseEntity.ok(calls);
    }

    //  GET /api/emergency/calls/pending.
    //    Pending calls only
    @GetMapping("/calls/pending")
    public ResponseEntity<List<EmergencyCall>> getPendingCalls() {
        return ResponseEntity.ok(emergencyService.getPendingCalls());
    }
    // 4. GET /api/emergency/call/{id}
    //    one specific call take
    //  /api/emergency/call/1
    @GetMapping("/call/{id}")
    public ResponseEntity<EmergencyCall> getCallById(@PathVariable Integer id) {
        // Java 8 Feature: Optional → map → orElse
        return emergencyService.getCallById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 5. PUT /api/emergency/call/{id}/dispatch
    //    Ambulance dispatch
    @PutMapping("/call/{id}/dispatch")
    public ResponseEntity<EmergencyCall> dispatchCall(@PathVariable Integer id) {
        EmergencyCall dispatched = emergencyService.dispatchCall(id);
        return ResponseEntity.ok(dispatched);
    }

    // 6. PUT /api/emergency/call/{id}/complete
    //    Call complete
    @PutMapping("/call/{id}/complete")
    public ResponseEntity<EmergencyCall> completeCall(@PathVariable Integer id) {
        EmergencyCall completed = emergencyService.completeCall(id);
        return ResponseEntity.ok(completed);
    }
}