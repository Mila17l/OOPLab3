package com.example.lab3.controller;

import com.example.lab3.entity.*;
import com.example.lab3.service.DeviceService;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class DeviceController {
    
    @Autowired
    private DeviceService deviceService;
    
    // ========== Главная страница ==========
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("rooms", deviceService.getAllRooms());
        model.addAttribute("allDevices", deviceService.getAllDevices());
        model.addAttribute("allSensors", deviceService.getAllSensors());
        model.addAttribute("allActuators", deviceService.getAllActuators());
        return "index";
    }
    
    // ========== Страница комнаты ==========
    @GetMapping("/room/{id}")
    @Transactional
    public String roomPage(@PathVariable Long id, Model model) {
        Room room = deviceService.getRoomById(id);
        if (room == null) {
            return "redirect:/";
        }
        
        List<Sensor> sensors = new ArrayList<>();
        List<Actuator> actuators = new ArrayList<>();
        
        for (Device device : room.getDevices()) {
            if (device instanceof Sensor) {
                sensors.add((Sensor) device);
            } else if (device instanceof Actuator) {
                actuators.add((Actuator) device);
            }
        }
        
        model.addAttribute("room", room);
        model.addAttribute("sensors", sensors);
        model.addAttribute("actuators", actuators);
        model.addAttribute("rooms", deviceService.getAllRooms());
        
        return "room";
    }
    
    // ========== Сенсоры ==========
    @GetMapping("/room/{roomId}/sensor/add")
    public String addSensorForm(@PathVariable Long roomId, Model model) {
        model.addAttribute("sensor", new Sensor());
        model.addAttribute("roomId", roomId);
        return "sensor-form";
    }
    
    @PostMapping("/sensor/save")
    public String saveSensor(@ModelAttribute Sensor sensor, @RequestParam Long roomId) {
        deviceService.saveSensor(sensor, roomId);
        return "redirect:/room/" + roomId;
    }
    
    @GetMapping("/sensor/{id}/edit")
    public String editSensor(@PathVariable Long id, Model model) {
        Sensor sensor = deviceService.getSensorById(id);
        if (sensor == null) {
            return "redirect:/";
        }
        model.addAttribute("sensor", sensor);
        model.addAttribute("roomId", sensor.getRoom().getRoomId());
        model.addAttribute("rooms", deviceService.getAllRooms());
        return "sensor-edit";
    }
    
    @PostMapping("/sensor/update")
    public String updateSensor(@RequestParam Long deviceId,
                               @RequestParam String name,
                               @RequestParam String sensorType,
                               @RequestParam(required = false) Double powerConsumption,
                               @RequestParam(required = false) Integer pollingFrequency,
                               @RequestParam(required = false) Double minThreshold,
                               @RequestParam(required = false) Double maxThreshold,
                               @RequestParam(required = false) Long newRoomId,
                               @RequestParam Long roomId) {
        
        deviceService.updateSensor(deviceId, name, sensorType, powerConsumption, 
                                   pollingFrequency, minThreshold, maxThreshold, newRoomId);
        
        Long returnRoomId = (newRoomId != null && newRoomId > 0) ? newRoomId : roomId;
        return "redirect:/room/" + returnRoomId;
    }
    
    @GetMapping("/sensor/{id}/delete")
    public String deleteSensor(@PathVariable Long id) {
        Long roomId = deviceService.getRoomIdByDeviceId(id);
        deviceService.deleteSensor(id);
        return "redirect:/room/" + roomId;
    }
    
    @GetMapping("/sensor/{id}/read")
    @ResponseBody
    public String readSensor(@PathVariable Long id) {
        return deviceService.readSensorData(id);
    }
    
    @GetMapping("/sensor/{id}/set-thresholds")
    public String setThresholds(@PathVariable Long id,
                                @RequestParam double min,
                                @RequestParam double max) {
        deviceService.setSensorThresholds(id, min, max);
        Long roomId = deviceService.getRoomIdByDeviceId(id);
        return "redirect:/room/" + roomId;
    }
    
    // ========== Исполнители ==========
    @GetMapping("/room/{roomId}/actuator/add")
    public String addActuatorForm(@PathVariable Long roomId, Model model) {
        model.addAttribute("actuator", new Actuator());
        model.addAttribute("roomId", roomId);
        return "actuator-form";
    }
    
    @PostMapping("/actuator/save")
    public String saveActuator(@ModelAttribute Actuator actuator, @RequestParam Long roomId) {
        deviceService.saveActuator(actuator, roomId);
        return "redirect:/room/" + roomId;
    }
    
    @GetMapping("/actuator/{id}/edit")
    public String editActuator(@PathVariable Long id, Model model) {
        Actuator actuator = deviceService.getActuatorById(id);
        if (actuator == null) {
            return "redirect:/";
        }
        model.addAttribute("actuator", actuator);
        model.addAttribute("roomId", actuator.getRoom().getRoomId());
        model.addAttribute("rooms", deviceService.getAllRooms());
        return "actuator-edit";
    }
    
    @PostMapping("/actuator/update")
    public String updateActuator(@RequestParam Long deviceId,
                                 @RequestParam String name,
                                 @RequestParam String impactType,
                                 @RequestParam(required = false) Double powerConsumption,
                                 @RequestParam(required = false) Double power,
                                 @RequestParam(required = false) String mode,
                                 @RequestParam(required = false) Long newRoomId,
                                 @RequestParam Long roomId) {
        
        deviceService.updateActuator(deviceId, name, impactType, powerConsumption, power, mode, newRoomId);
        
        Long returnRoomId = (newRoomId != null && newRoomId > 0) ? newRoomId : roomId;
        return "redirect:/room/" + returnRoomId;
    }
    
    @GetMapping("/actuator/{id}/delete")
    public String deleteActuator(@PathVariable Long id) {
        Long roomId = deviceService.getRoomIdByDeviceId(id);
        deviceService.deleteActuator(id);
        return "redirect:/room/" + roomId;
    }
    
    @GetMapping("/actuator/{id}/set-power")
    public String setPower(@PathVariable Long id, @RequestParam double power) {
        deviceService.setActuatorPower(id, power);
        Long roomId = deviceService.getRoomIdByDeviceId(id);
        return "redirect:/room/" + roomId;
    }
    
    @GetMapping("/actuator/{id}/set-mode")
    public String setMode(@PathVariable Long id, @RequestParam String mode) {
        deviceService.setActuatorMode(id, mode);
        Long roomId = deviceService.getRoomIdByDeviceId(id);
        return "redirect:/room/" + roomId;
    }
    
    @GetMapping("/actuator/{id}/schedule-on")
    public String scheduleOn(@PathVariable Long id, @RequestParam int minutes) {
        deviceService.scheduleActuatorOn(id, minutes);
        Long roomId = deviceService.getRoomIdByDeviceId(id);
        return "redirect:/room/" + roomId;
    }
    
    @GetMapping("/actuator/{id}/schedule-off")
    public String scheduleOff(@PathVariable Long id, @RequestParam int minutes) {
        deviceService.scheduleActuatorOff(id, minutes);
        Long roomId = deviceService.getRoomIdByDeviceId(id);
        return "redirect:/room/" + roomId;
    }
    
    // ========== Общие методы для устройств ==========
    @GetMapping("/device/{id}/on")
    public String turnOn(@PathVariable Long id) {
        deviceService.turnOnDevice(id);
        Long roomId = deviceService.getRoomIdByDeviceId(id);
        return "redirect:/room/" + roomId;
    }
    
    @GetMapping("/device/{id}/off")
    public String turnOff(@PathVariable Long id) {
        deviceService.turnOffDevice(id);
        Long roomId = deviceService.getRoomIdByDeviceId(id);
        return "redirect:/room/" + roomId;
    }
    
    @GetMapping("/device/{id}/reset")
    public String resetDevice(@PathVariable Long id) {
        deviceService.resetDevice(id);
        Long roomId = deviceService.getRoomIdByDeviceId(id);
        return "redirect:/room/" + roomId;
    }
    
    @GetMapping("/device/{id}/status")
    @ResponseBody
    public String getDeviceStatus(@PathVariable Long id) {
        return deviceService.getDeviceStatus(id);
    }
    
    // ========== Комнаты ==========
    @GetMapping("/room/add")
    public String addRoomForm(Model model) {
        model.addAttribute("room", new Room());
        return "room-form";
    }
    
    @PostMapping("/room/save")
    public String saveRoom(@ModelAttribute Room room) {
        deviceService.saveRoom(room);
        return "redirect:/";
    }
    
    @GetMapping("/room/{id}/delete")
    public String deleteRoom(@PathVariable Long id) {
        deviceService.deleteRoom(id);
        return "redirect:/";
    }

    // ========== Быстрое создание с параметрами ==========
    @GetMapping("/room/{roomId}/sensor/quick")
    public String quickAddSensor(@PathVariable Long roomId) {
        Sensor sensor = new Sensor("Датчик температуры", "Температура", 10.0, 2);
        deviceService.saveSensor(sensor, roomId);
        return "redirect:/room/" + roomId;
    }

    @GetMapping("/room/{roomId}/actuator/quick")
    public String quickAddActuator(@PathVariable Long roomId) {
        Actuator actuator = new Actuator("Исполнитель", "Освещение", 50.0, 75.0, "night");
        deviceService.saveActuator(actuator, roomId);
        return "redirect:/room/" + roomId;
    }
}