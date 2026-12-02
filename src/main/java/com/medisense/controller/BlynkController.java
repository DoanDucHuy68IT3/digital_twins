package com.medisense.controller;

import com.medisense.dto.BlynkPinRequest;
import com.medisense.dto.BlynkPinResponse;
import com.medisense.dto.BlynkRequest;
import com.medisense.dto.BlynkResponse;
import com.medisense.service.BlynkService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/blynk")
public class BlynkController {

    private final BlynkService blynkService;

    public BlynkController(BlynkService blynkService) {
        this.blynkService = blynkService;
    }

    // ================= BLYNK =================

    // GET /api/blynk?userId=1
    @GetMapping
    public List<BlynkResponse> list(@RequestParam Long userId) {
        return blynkService.findByUser(userId).stream()
                .map(BlynkResponse::from).collect(Collectors.toList());
    }

    // GET /api/blynk/5
    @GetMapping("/{id}")
    public BlynkResponse get(@PathVariable Long id) {
        return BlynkResponse.from(blynkService.findById(id));
    }

    // POST /api/blynk
    @PostMapping
    public ResponseEntity<BlynkResponse> create(@Valid @RequestBody BlynkRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BlynkResponse.from(blynkService.create(req)));
    }

    // PUT /api/blynk/5
    @PutMapping("/{id}")
    public BlynkResponse update(@PathVariable Long id, @Valid @RequestBody BlynkRequest req) {
        return BlynkResponse.from(blynkService.update(id, req));
    }

    // DELETE /api/blynk/5
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        blynkService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/blynk/5/push?temperature=33.5&humidity=66&soilMoisture=45&rain=0
    @PostMapping("/{id}/push")
    public ResponseEntity<Void> push(@PathVariable Long id,
                                     @RequestParam(required = false) BigDecimal temperature,
                                     @RequestParam(required = false) BigDecimal humidity,
                                     @RequestParam(required = false) BigDecimal soilMoisture,
                                     @RequestParam(required = false) Integer rain) {
        blynkService.pushSensorData(id, temperature, humidity, soilMoisture, rain);
        return ResponseEntity.ok().build();
    }

    // ================= PIN (Virtual Pin) =================

    // GET /api/blynk/5/pins
    @GetMapping("/{id}/pins")
    public List<BlynkPinResponse> listPins(@PathVariable Long id) {
        return blynkService.listPins(id).stream()
                .map(BlynkPinResponse::from).collect(Collectors.toList());
    }

    // POST /api/blynk/5/pins
    @PostMapping("/{id}/pins")
    public ResponseEntity<BlynkPinResponse> addPin(@PathVariable Long id,
                                                   @Valid @RequestBody BlynkPinRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BlynkPinResponse.from(blynkService.addPin(id, req)));
    }

    // PUT /api/blynk/pins/12
    @PutMapping("/pins/{pinId}")
    public BlynkPinResponse updatePin(@PathVariable Long pinId,
                                      @Valid @RequestBody BlynkPinRequest req) {
        return BlynkPinResponse.from(blynkService.updatePin(pinId, req));
    }

    // DELETE /api/blynk/pins/12
    @DeleteMapping("/pins/{pinId}")
    public ResponseEntity<Void> deletePin(@PathVariable Long pinId) {
        blynkService.deletePin(pinId);
        return ResponseEntity.noContent().build();
    }
}