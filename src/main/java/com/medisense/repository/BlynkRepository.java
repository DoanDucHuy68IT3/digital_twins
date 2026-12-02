package com.medisense.repository;

import com.medisense.entity.Blynk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BlynkRepository extends JpaRepository<Blynk, Long> {

    List<Blynk> findByUserId(Long userId);

    List<Blynk> findByUserIdAndActiveTrue(Long userId);

    boolean existsByBlynkToken(String blynkToken);
}