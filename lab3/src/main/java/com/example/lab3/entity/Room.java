package com.example.lab3.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Room")
@Data
public class Room {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RoomId")
    private Long roomId;
    
    @Column(name = "RoomName", length = 100, nullable = false, unique = true)
    private String roomName;
    
    @Column(name = "Floor")
    private Integer floor;
    
    @Column(name = "Description")
    private String description;
    
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Device> devices;
    
    // ========== Конструктор по умолчанию ==========
    public Room() {
        this.roomName = "Новая комната";
        this.floor = 1;
        this.description = "";
        this.devices = new ArrayList<>();
    }

    // ========== Конструктор с параметрами ==========
    public Room(String roomName, Integer floor, String description) {
        this.roomName = roomName != null ? roomName : "Новая комната";
        this.floor = floor != null ? floor : 1;
        this.description = description != null ? description : "";
        this.devices = new ArrayList<>();
    }
    
    // ========== Методы ==========
    public void addDevice(Device device) {
        devices.add(device);
        device.setRoom(this);
    }
    
    public void removeDevice(Device device) {
        devices.remove(device);
        device.setRoom(null);
    }
    
    public String getInfo() {
        return String.format("Комната: %s (Этаж: %d)", roomName, floor);
    }
}