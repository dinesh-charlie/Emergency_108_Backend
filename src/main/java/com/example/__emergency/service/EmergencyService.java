package com.example.__emergency.service;

import com.example.__emergency.model.EmergencyCall;
import com.example.__emergency.repository.EmergencyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

//@service=business logic layer
@Service
public class EmergencyService {
    //autowired=spring automatic inject to object will create
    @Autowired
    private EmergencyRepository emergencyRepository;

    //new emergency call will be saving
    public EmergencyCall createCall(EmergencyCall call) {
        call.setCallStatus(EmergencyCall.CallStatus.PENDING);
        call.setCalledAt(LocalDateTime.now());
        //database la save
        return emergencyRepository.save(call);
    }

    // take all calls
    public List<EmergencyCall> getAllCalls() {
        //java 8 features:stream+lambda
        //database into take Canceled list filtered return

        return emergencyRepository.findAll()
                .stream()
                .filter(call -> call.getCallStatus() != EmergencyCall.CallStatus.CANCELLED)
                .toList();
    }


    //id to take one call
//optional null point error handled
    public Optional<EmergencyCall> getCallById(Integer id) {
        return emergencyRepository.findById(id);
    }

    //pending calls only take
    public List<EmergencyCall> getPendingCalls() {
        return emergencyRepository.findByCallStatus(EmergencyCall.CallStatus.PENDING);

    }
    //CALL dispatching
    public EmergencyCall dispatchCall(Integer id){
        //java 8: Optional.orElseThrow
        EmergencyCall call=emergencyRepository.findById(id)
                .orElseThrow(()->new RuntimeException("call not found:"+id));
        call.setCallStatus(EmergencyCall.CallStatus.DISPATCHED);
        call.setDispatchedAt(LocalDateTime.now());
        return emergencyRepository.save(call);

    }
   //call complete
    public EmergencyCall completeCall(Integer id){
        EmergencyCall call= (EmergencyCall) emergencyRepository.findById(id)
                .orElseThrow(()->new RuntimeException("call not found"+id));
        call.setCallStatus(EmergencyCall.CallStatus.COMPLETED );
        return emergencyRepository.save(call);
    }
}