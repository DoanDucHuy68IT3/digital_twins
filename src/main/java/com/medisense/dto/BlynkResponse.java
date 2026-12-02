package com.medisense.dto;

import com.medisense.entity.Blynk;

import java.time.LocalDateTime;

public class BlynkResponse {
    public Long id;
    public Long userId;
    public String name;
    public String tokenMasked;
    public String vpinTemperature, vpinHumidity, vpinPressure, vpinLight;
    public Boolean active;
    public LocalDateTime createdAt, updatedAt;

    public static BlynkResponse from(Blynk b) {
        BlynkResponse r = new BlynkResponse();
        r.id = b.getId();
        r.userId = b.getUser().getId();
        r.name = b.getName();
        String t = b.getBlynkToken();
        r.tokenMasked = t.length() > 4 ? "****" + t.substring(t.length() - 4) : "****";
        r.vpinTemperature = b.getVpinTemperature();
        r.vpinHumidity = b.getVpinHumidity();
        r.vpinPressure = b.getVpinPressure();
        r.vpinLight = b.getVpinLight();
        r.active = b.getActive();
        r.createdAt = b.getCreatedAt();
        r.updatedAt = b.getUpdatedAt();
        return r;
    }
}