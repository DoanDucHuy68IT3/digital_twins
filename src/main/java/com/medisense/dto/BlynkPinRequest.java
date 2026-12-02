package com.medisense.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class BlynkPinRequest {
    @NotBlank
    @Pattern(regexp = "^V\\d{1,3}$", message = "Chân phải dạng V0, V1, ...")
    private String vpin;

    @NotBlank
    @Pattern(regexp = "^(TEMPERATURE|HUMIDITY|PRESSURE|LIGHT)$", message = "Loại cảm biến không hợp lệ")
    private String sensor;

    @Size(max = 100)
    private String label;

    private Boolean active = true;

    public String getVpin() { return vpin; }
    public void setVpin(String vpin) { this.vpin = vpin; }
    public String getSensor() { return sensor; }
    public void setSensor(String sensor) { this.sensor = sensor; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}