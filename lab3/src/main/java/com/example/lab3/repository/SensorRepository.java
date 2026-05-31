package com.example.lab3.repository;

import com.example.lab3.entity.Sensor;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface SensorRepository extends CrudRepository<Sensor, Long> {
    List<Sensor> findBySensorType(String sensorType);
    List<Sensor> findByIsActive(Boolean isActive);
   // List<Sensor> findByRoomRoomId(Long roomId);
}