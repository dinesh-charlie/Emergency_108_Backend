package com.example.__emergency.controller;


import com.example.__emergency.model.EmergencyCall;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import java.util.Map;

@Controller
public class LocationController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    // React → this point to location send
    @MessageMapping("/location.update")
    public void updateLocation(Map<String, Object> location) {

        // connected client boardcasting
        messagingTemplate.convertAndSend("/topic/ambulance-location", location);
    }
}