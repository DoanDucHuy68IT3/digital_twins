package com.medisense.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "blynk")
public class Blynk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "name", length = 100)
    private String name;

    @Column(name = "blynk_token", nullable = false, unique = true, length = 64)
    private String blynkToken;

    @Column(name = "vpin_temperature", nullable = false, length = 10)
    private String vpinTemperature = "V0";

    @Column(name = "vpin_humidity", nullable = false, length = 10)
    private String vpinHumidity = "V1";

    @Column(name = "vpin_pressure", nullable = false, length = 10)
    private String vpinPressure = "V2";

    @Column(name = "vpin_light", nullable = false, length = 10)
    private String vpinLight = "V3";

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}