package com.example.market.dto;

import jakarta.validation.constraints.NotBlank;

public class ActivateRequest {
    @NotBlank
    private String deviceId;

    @NotBlank
    private String deviceName;

    // Геттеры и сеттеры
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }
}