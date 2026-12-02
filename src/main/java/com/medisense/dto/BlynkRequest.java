package com.medisense.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BlynkRequest {
    @NotNull
    private Long userId;

    @Size(max = 100)
    private String name;

    @NotBlank @Size(max = 64)
    private String blynkToken;

    private String vpinTemperature = "V0";
    private String vpinHumidity = "V1";
    private String vpinPressure = "V2";
    private String vpinLight = "V3";
    private Boolean active = true;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBlynkToken() { return blynkToken; }
    public void setBlynkToken(String blynkToken) { this.blynkToken = blynkToken; }
    public String getVpinTemperature() { return vpinTemperature; }
    public void setVpinTemperature(String v) { this.vpinTemperature = v; }
    public String getVpinHumidity() { return vpinHumidity; }
    public void setVpinHumidity(String v) { this.vpinHumidity = v; }
    public String getVpinPressure() { return vpinPressure; }
    public void setVpinPressure(String v) { this.vpinPressure = v; }
    public String getVpinLight() { return vpinLight; }
    public void setVpinLight(String v) { this.vpinLight = v; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}