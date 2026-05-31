package com.example.lab3.service;

import com.example.lab3.entity.*;
import com.example.lab3.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class DeviceService {
    
    @Autowired
    private DeviceRepository deviceRepository;
    
    @Autowired
    private SensorRepository sensorRepository;
    
    @Autowired
    private ActuatorRepository actuatorRepository;
    
    @Autowired
    private RoomRepository roomRepository;
    
    // ========== Room ==========
    public List<Room> getAllRooms() {
        return (List<Room>) roomRepository.findAll();
    }
    
    public Room getRoomById(Long id) {
        return roomRepository.findById(id).orElse(null);
    }
    
    public Room saveRoom(Room room) {
        return roomRepository.save(room);
    }
    
    public void deleteRoom(Long id) {
        roomRepository.deleteById(id);
    }
    
    // ========== Sensor ==========
    public List<Sensor> getAllSensors() {
        return (List<Sensor>) sensorRepository.findAll();
    }
    
    public Sensor getSensorById(Long id) {
        return sensorRepository.findById(id).orElse(null);
    }
    
    public Sensor saveSensor(Sensor sensor, Long roomId) {
        Room room = roomRepository.findById(roomId).orElse(null);
        if (room != null) {
            sensor.setRoom(room); 
            room.addDevice(sensor);
            roomRepository.save(room);
        }
        return sensorRepository.save(sensor);
    }
    
    public Sensor updateSensor(Long deviceId, String name, String sensorType, 
                            Double powerConsumption, Integer pollingFrequency,
                            Double minThreshold, Double maxThreshold, Long newRoomId) {
        Sensor sensor = sensorRepository.findById(deviceId).orElse(null);
        if (sensor != null) {
            sensor.setName(name);
            sensor.setSensorType(sensorType);
            if (powerConsumption != null) sensor.setPowerConsumption(powerConsumption);
            if (pollingFrequency != null) sensor.setPollingFrequency(pollingFrequency);
            if (minThreshold != null) sensor.setMinThreshold(minThreshold);
            if (maxThreshold != null) sensor.setMaxThreshold(maxThreshold);
            
            if (newRoomId != null && newRoomId > 0) {
                Room newRoom = roomRepository.findById(newRoomId).orElse(null);
                if (newRoom != null) {
                    Room oldRoom = sensor.getRoom(); // Удаляем из старой комнаты
                    if (oldRoom != null) {
                        oldRoom.removeDevice(sensor);
                        roomRepository.save(oldRoom);
                    }
                    // Добавляем в новую комнату
                    sensor.setRoom(newRoom);
                    newRoom.addDevice(sensor);
                    roomRepository.save(newRoom);
                }
            }
            sensorRepository.save(sensor);
        }
        return sensor;
    }
    
    public void deleteSensor(Long id) {
        Sensor sensor = sensorRepository.findById(id).orElse(null);
        if (sensor != null) {
            Room room = sensor.getRoom();
            if (room != null) {
                room.removeDevice(sensor);
                roomRepository.save(room);  // Сохраняем комнату после удаления устройства
            }
            sensorRepository.deleteById(id);
        }
    }
    
    public String readSensorData(Long id) {
        Sensor sensor = sensorRepository.findById(id).orElse(null);
        if (sensor == null) return "Сенсор не найден";
        if (!sensor.getIsActive()) return "Сенсор выключен. Включите сенсор";
        return String.format("Показание: %.2f", sensor.getData());
    }
    
    public void setSensorThresholds(Long id, double min, double max) {
        Sensor sensor = sensorRepository.findById(id).orElse(null);
        if (sensor != null) {
            sensor.setThresholds(min, max);
            sensorRepository.save(sensor);
        }
    }
    
    // ========== Actuator ==========
    public List<Actuator> getAllActuators() {
        return (List<Actuator>) actuatorRepository.findAll();
    }
    
    public Actuator getActuatorById(Long id) {
        return actuatorRepository.findById(id).orElse(null);
    }
    
    public Actuator saveActuator(Actuator actuator, Long roomId) {
        Room room = roomRepository.findById(roomId).orElse(null);
        if (room != null) {
            actuator.setRoom(room);
            room.addDevice(actuator);
            roomRepository.save(room);
        }
        return actuatorRepository.save(actuator);
    }
    
    public Actuator updateActuator(Long deviceId, String name, String impactType,
                                Double powerConsumption, Double power, String mode, Long newRoomId) {
        Actuator actuator = actuatorRepository.findById(deviceId).orElse(null);
        if (actuator != null) {
            actuator.setName(name);
            actuator.setImpactType(impactType);
            if (powerConsumption != null) actuator.setPowerConsumption(powerConsumption);
            if (power != null) actuator.setPower(power);
            if (mode != null) actuator.setMode(mode);
            
            if (newRoomId != null && newRoomId > 0) {
                Room newRoom = roomRepository.findById(newRoomId).orElse(null);
                if (newRoom != null) {
                    Room oldRoom = actuator.getRoom(); // Удаляем из старой комнаты
                    if (oldRoom != null) {
                        oldRoom.removeDevice(actuator);
                        roomRepository.save(oldRoom);
                    }
                    // Добавляем в новую комнату
                    actuator.setRoom(newRoom);
                    newRoom.addDevice(actuator);
                    roomRepository.save(newRoom);
                }
            }
            actuatorRepository.save(actuator);
        }
        return actuator;
    }
    
    public void deleteActuator(Long id) {
        Actuator actuator = actuatorRepository.findById(id).orElse(null);
        if (actuator != null) {
            Room room = actuator.getRoom();
            if (room != null) {
                room.removeDevice(actuator);
                roomRepository.save(room);
            }
            actuatorRepository.deleteById(id);
        }
    }
    
    public void setActuatorPower(Long id, double power) {
        Actuator actuator = actuatorRepository.findById(id).orElse(null);
        if (actuator != null && actuator.getIsActive()) {
            actuator.setPower(power);
            actuatorRepository.save(actuator);
        }
    }
    
    public void setActuatorMode(Long id, String mode) {
        Actuator actuator = actuatorRepository.findById(id).orElse(null);
        if (actuator != null && actuator.getIsActive()) {
            if ("day".equals(mode)) actuator.dayMode();
            else if ("night".equals(mode)) actuator.nightMode();
            actuatorRepository.save(actuator);
        }
    }
    
    public void scheduleActuatorOn(Long id, int minutes) {
        Actuator actuator = actuatorRepository.findById(id).orElse(null);
        if (actuator != null && !actuator.getIsActive()) {
            actuator.turnOnAfterMinutes(minutes);
            actuatorRepository.save(actuator);
        }
    }
    
    public void scheduleActuatorOff(Long id, int minutes) {
        Actuator actuator = actuatorRepository.findById(id).orElse(null);
        if (actuator != null && actuator.getIsActive()) {
            actuator.turnOffAfterMinutes(minutes);
            actuatorRepository.save(actuator);
        }
    }
    
    // ========== Device (общие методы) ==========
    public void turnOnDevice(Long id) {
        Device device = deviceRepository.findById(id).orElse(null);
        if (device != null) {
            device.activate();
            deviceRepository.save(device);
        }
    }
    
    public void turnOffDevice(Long id) {
        Device device = deviceRepository.findById(id).orElse(null);
        if (device != null) {
            device.deactivate();
            deviceRepository.save(device);
        }
    }
    
    public void resetDevice(Long id) {
        Device device = deviceRepository.findById(id).orElse(null);
        if (device instanceof Sensor) ((Sensor) device).reset();
        else if (device instanceof Actuator) ((Actuator) device).reset();
        else if (device != null) device.reset();
        if (device != null) deviceRepository.save(device);
    }
    
    public String getDeviceStatus(Long id) {
        Device device = deviceRepository.findById(id).orElse(null);
        return device != null ? device.getStatus() : "Устройство не найдено";
    }
    
    public Long getRoomIdByDeviceId(Long deviceId) {
        Device device = deviceRepository.findById(deviceId).orElse(null);
        if (device instanceof Sensor) {
            Sensor sensor = (Sensor) device;
            return sensor.getRoom() != null ? sensor.getRoom().getRoomId() : null;
        } else if (device instanceof Actuator) {
            Actuator actuator = (Actuator) device;
            return actuator.getRoom() != null ? actuator.getRoom().getRoomId() : null;
        }
        return null;
    }
    
    //public List<Sensor> getSensorsByRoom(Long roomId) {
    //    return sensorRepository.findByRoomRoomId(roomId);
    //}
    
    //public List<Actuator> getActuatorsByRoom(Long roomId) {
    //    return actuatorRepository.findByRoomRoomId(roomId);
    //}

    // ========== Device ==========
    public List<Device> getAllDevices() {
        return (List<Device>) deviceRepository.findAll();
    }

}