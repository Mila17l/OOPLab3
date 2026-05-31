package com.example.lab3.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Timer;
import java.util.TimerTask;

@Entity
@Table(name = "Actuator")
@PrimaryKeyJoinColumn(name = "DeviceId")
@Data
@EqualsAndHashCode(callSuper = true)
public class Actuator extends Device {
    
    @Column(name = "ImpactType", length = 50, nullable = false)
    private String impactType;
    
    @Column(name = "Power") 
    private Double power;
    
    @Column(name = "Mode", length = 20)
    private String mode;
    
    private transient Timer timer;
    
    // ========== Конструктор по умолчанию ==========
    public Actuator() {
        super();
        this.impactType = "Освещение";
        this.power = 0.0;
        this.mode = "day";
    }

    // ========== Конструктор с параметрами ==========
    public Actuator(String name, String impactType, Double powerConsumption, Double power, String mode) {
        super(name, powerConsumption);
        this.impactType = impactType != null ? impactType : "Освещение";
        this.power = power != null ? power : 0.0;
        this.mode = mode != null ? mode : "day";
    }
    
    // ========== Методы ==========
    public void turnOnAfterMinutes(int minutes) {
        if (!getIsActive()) {
            timer = new Timer();
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    activate();
                    timer.cancel();
                }
            }, minutes * 60000L);
        }
    }
    
    public void turnOffAfterMinutes(int minutes) {
        if (getIsActive()) {
            timer = new Timer();
            timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    deactivate();
                    timer.cancel();
                }
            }, minutes * 60000L);
        }
    }
    
    public void dayMode() {
        if (!getIsActive()) {
            throw new IllegalStateException("Устройство не активно");
        }
        this.mode = "day";
        this.power = 100.0;
    }
    
    public void nightMode() {
        if (!getIsActive()) {
            throw new IllegalStateException("Устройство не активно");
        }
        this.mode = "night";
        this.power = 20.0;
    }
    
    @Override
    public String getStatus() {
        String modeText = "day".equals(mode) ? "Дневной" : "Ночной";
        return String.format("%s\nТип воздействия: %s, Мощность: %.2f%%\nРежим: %s",
            super.getStatus(), impactType, power, modeText);
    }
    
    @Override
    public void reset() {
        super.reset();
        this.power = 0.0;
        this.mode = "day";
    }
}