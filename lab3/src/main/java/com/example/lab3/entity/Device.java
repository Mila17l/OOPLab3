package com.example.lab3.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "Device")
@Data
public abstract class Device {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DeviceId")
    private Long deviceId;
    
    @Column(name = "Name", length = 100, nullable = false)
    private String name;
    
    @Column(name = "IsActive")
    private Boolean isActive;
    
    @Column(name = "PowerConsumption")
    private Double powerConsumption;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "RoomId")
    @JsonIgnore
    private Room room;
    
    // ========== Конструктор по умолчанию ==========
    public Device() {
        this.name = "Новое устройство";
        this.isActive = false;
        this.powerConsumption = 10.0;
    }

    // ========== Конструктор с параметрами ==========
    public Device(String name, Double powerConsumption) {
        this.name = name;
        this.isActive = false;
        this.powerConsumption = powerConsumption != null ? powerConsumption : 10.0;
    }
    
    // ========== Методы ==========
    public void activate() {
        this.isActive = true;
    }
    
    public void deactivate() {
        this.isActive = false;
    }
    
    public String getStatus() {
        return String.format("Устройство: %s, Активно: %s, Потребление: %.2f Вт",
            name, isActive, powerConsumption);
    }
    
    public void reset() {
        this.isActive = false;
        this.powerConsumption = 10.0;
    }
    
    public String getRoomName() {
        return room != null ? room.getRoomName() : "Не назначена";
    }
}
