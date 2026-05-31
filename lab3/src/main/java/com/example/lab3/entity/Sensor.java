package com.example.lab3.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.Random;

@Entity
@Table(name = "Sensor")
@PrimaryKeyJoinColumn(name = "DeviceId")
@Data
@EqualsAndHashCode(callSuper = true)
public class Sensor extends Device {
    
    @Column(name = "SensorType", length = 50, nullable = false)
    private String sensorType;
    
    @Column(name = "PollingFrequency")
    private Integer pollingFrequency;
    
    @Column(name = "MinThreshold")
    private Double minThreshold;
    
    @Column(name = "MaxThreshold")
    private Double maxThreshold;
    
    private transient Random random;
    
    // ========== Конструктор по умолчанию ==========
    public Sensor() {
        super();
        this.sensorType = "Температура";
        this.pollingFrequency = 1;
        this.minThreshold = 0.0;
        this.maxThreshold = 100.0;
        this.random = new Random();
    }

    // ========== Конструктор с параметрами ==========
    public Sensor(String name, String sensorType, Double powerConsumption, Integer pollingFrequency) {
        super(name, powerConsumption);
        this.sensorType = sensorType != null ? sensorType : "Температура";
        this.pollingFrequency = pollingFrequency != null ? pollingFrequency : 1;
        this.minThreshold = 0.0;
        this.maxThreshold = 100.0;
        this.random = new Random();
    }
    
    // ========== Методы ==========
    public double getData() {
        if (!getIsActive()) {
            throw new IllegalStateException("Сенсор не активен");
        }
        double value = random.nextDouble() * 200;
        return Math.round(value * 100.0) / 100.0;
    }
    
    public void setThresholds(double min, double max) {
        this.minThreshold = min;
        this.maxThreshold = max;
        if (this.minThreshold > this.maxThreshold) {
            double temp = this.minThreshold;
            this.minThreshold = this.maxThreshold;
            this.maxThreshold = temp;
        }
    }
    
    @Override
    public String getStatus() {
        return String.format("Устройство: %s, Активно: %s, Потребление: %.2f Вт\nТип: %s, Частота: %d сек\nДиапазон: [%.2f - %.2f]",
            getName(), getIsActive(), getPowerConsumption(), sensorType, pollingFrequency, minThreshold, maxThreshold);
    }
    
    @Override
    public void reset() {
        super.reset();
        this.pollingFrequency = 1;
        this.minThreshold = 0.0;
        this.maxThreshold = 100.0;
    }
}