package com.medisense.dto;

import com.medisense.entity.BlynkPin;

public class BlynkPinResponse {
    public Long id;
    public Long blynkId;
    public String vpin, sensor, label;
    public Boolean active;

    public static BlynkPinResponse from(BlynkPin p) {
        BlynkPinResponse r = new BlynkPinResponse();
        r.id = p.getId();
        r.blynkId = p.getBlynk().getId();
        r.vpin = p.getVpin();
        r.sensor = p.getSensor();
        r.label = p.getLabel();
        r.active = p.getActive();
        return r;
    }
}