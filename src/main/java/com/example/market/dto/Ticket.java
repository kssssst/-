package com.example.market.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.Instant;

public class Ticket {
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private Instant serverDate;

    private long ttl; // время жизни в секундах

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private Instant activationDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "UTC")
    private Instant expirationDate;

    private Long userId;
    private Long deviceId;
    private boolean blocked;

    // Геттеры и сеттеры
    public Instant getServerDate() { return serverDate; }
    public void setServerDate(Instant serverDate) { this.serverDate = serverDate; }

    public long getTtl() { return ttl; }
    public void setTtl(long ttl) { this.ttl = ttl; }

    public Instant getActivationDate() { return activationDate; }
    public void setActivationDate(Instant activationDate) { this.activationDate = activationDate; }

    public Instant getExpirationDate() { return expirationDate; }
    public void setExpirationDate(Instant expirationDate) { this.expirationDate = expirationDate; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getDeviceId() { return deviceId; }
    public void setDeviceId(Long deviceId) { this.deviceId = deviceId; }

    public boolean isBlocked() { return blocked; }
    public void setBlocked(boolean blocked) { this.blocked = blocked; }
}