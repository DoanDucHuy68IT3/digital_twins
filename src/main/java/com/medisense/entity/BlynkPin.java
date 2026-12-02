package com.medisense.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "blynk_pin")
public class BlynkPin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "blynk_id", nullable = false)
    private Blynk blynk;

    @Column(name = "vpin", nullable = false, length = 10)
    private String vpin;

    @Column(name = "sensor", nullable = false, length = 20)
    private String sensor;

    @Column(name = "label", length = 100)
    private String label;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public Blynk getBlynk() { return blynk; }
    public void setBlynk(Blynk blynk) { this.blynk = blynk; }
    public String getVpin() { return vpin; }
    public void setVpin(String vpin) { this.vpin = vpin; }
    public String getSensor() { return sensor; }
    public void setSensor(String sensor) { this.sensor = sensor; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}