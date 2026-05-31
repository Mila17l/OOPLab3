package com.example.lab3.repository;

import com.example.lab3.entity.Device;
import org.springframework.data.repository.CrudRepository;
import java.util.List;

public interface DeviceRepository extends CrudRepository<Device, Long> {
    List<Device> findByIsActive(Boolean isActive);
    List<Device> findByNameContaining(String namePart);
}