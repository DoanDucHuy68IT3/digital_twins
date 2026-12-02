package com.medisense.repository;

import com.medisense.entity.BlynkPin;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BlynkPinRepository extends JpaRepository<BlynkPin, Long> {
    List<BlynkPin> findByBlynkIdOrderByVpin(Long blynkId);
    List<BlynkPin> findByBlynkIdAndActiveTrue(Long blynkId);
    boolean existsByBlynkIdAndVpin(Long blynkId, String vpin);
}