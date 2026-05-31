package com.example.lab3.repository;

import com.example.lab3.entity.Actuator;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface ActuatorRepository extends CrudRepository<Actuator, Long> {
    List<Actuator> findByMode(String mode);
    List<Actuator> findByImpactType(String impactType);
    List<Actuator> findByIsActive(Boolean isActive);
   // List<Actuator> findByRoomRoomId(Long roomId);
}