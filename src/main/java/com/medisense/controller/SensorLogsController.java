package com.medisense.controller;

import com.medisense.dto.SensorDataRequest;
import com.medisense.entity.SensorLogs;
import com.medisense.service.BlynkService;
import com.medisense.service.SensorLogsService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/sensors")
@CrossOrigin
public class SensorLogsController {

    private final SensorLogsService sensorLogsService;
    private final BlynkService blynkService;

    // Constructor thủ công
    public SensorLogsController(SensorLogsService sensorLogsService,
                                BlynkService blynkService) {
        this.sensorLogsService = sensorLogsService;
        this.blynkService = blynkService;
    }

    // ==================================================
    // DTO RESPONSE
    // ==================================================
    public record SensorResponse(
            Long id,
            Long mcuId,
            BigDecimal temperature,
            BigDecimal humidity,
            BigDecimal soilMoisture,
            Integer rain,              // 0 = khô, 1 = có mưa
            LocalDateTime recordedAt
    ) {
    }

    // Chuyển Entity thành DTO
    private SensorResponse toResponse(SensorLogs log) {
        return new SensorResponse(
                log.getId(),
                log.getDeviceMcu().getId(),
                log.getTemperature(),
                log.getHumidity(),
                log.getSoilMoisture(),
                log.getRain(),
                log.getRecordedAt()
        );
    }

    // ==================================================
    // 1. ESP32 GỬI DỮ LIỆU  ->  LƯU DB  ->  CHUYỂN TIẾP BLYNK
    // POST /api/sensors/logs
    // ==================================================
    @PostMapping("/logs")
    public ResponseEntity<SensorResponse> receiveSensorData(
            @RequestBody SensorDataRequest request
    ) {
        // Bước 1: lưu vào MySQL
        SensorLogs log = sensorLogsService.saveSensorData(request);

        // Bước 2: chuyển tiếp lên Blynk (lỗi Blynk không làm hỏng việc lưu log)
        try {
            if (log.getDeviceMcu().getUser() != null) {
                Long userId = log.getDeviceMcu().getUser().getId();
                blynkService.pushToUser(
                        userId,
                        log.getTemperature(),
                        log.getHumidity(),
                        log.getSoilMoisture(),
                        log.getRain()
                );
            }
        } catch (Exception e) {
            System.err.println("Chuyển tiếp Blynk thất bại: " + e.getMessage());
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(log));
    }

    // ==================================================
    // 2. LẤY TOÀN BỘ DỮ LIỆU CẢM BIẾN (Hỗ trợ lọc ?mcuId=...)
    // GET /api/sensors/logs
    // ==================================================
    @GetMapping("/logs")
    public ResponseEntity<List<SensorResponse>> getAllLogs(
            @RequestParam(required = false) Long mcuId
    ) {
        List<SensorLogs> rawLogs = (mcuId != null)
                ? sensorLogsService.getSensorHistory(mcuId)
                : sensorLogsService.getAllSensorLogs();

        List<SensorResponse> logs = rawLogs
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(logs);
    }

    // ==================================================
    // 3. LẤY LỊCH SỬ THEO THIẾT BỊ
    // GET /api/sensors/logs/{deviceId}/history
    // ==================================================
    @GetMapping("/logs/{deviceId}/history")
    public ResponseEntity<List<SensorResponse>> getHistory(
            @PathVariable Long deviceId
    ) {
        List<SensorResponse> logs = sensorLogsService
                .getSensorHistory(deviceId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(logs);
    }

    // ==================================================
    // 4. LẤY DỮ LIỆU MỚI NHẤT (Trả 204 No Content nếu chưa có bản ghi)
    // GET /api/sensors/logs/{deviceId}/latest
    // ==================================================
    @GetMapping("/logs/{deviceId}/latest")
    public ResponseEntity<SensorResponse> getLatest(
            @PathVariable Long deviceId
    ) {
        SensorLogs log = sensorLogsService.getLatestSensorData(deviceId);
        if (log == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(toResponse(log));
    }

    // ==================================================
    // 5. ĐẾM SỐ BẢN GHI
    // GET /api/sensors/logs/{deviceId}/count
    // ==================================================
    @GetMapping("/logs/{deviceId}/count")
    public ResponseEntity<Long> countLogs(
            @PathVariable Long deviceId
    ) {
        long count = sensorLogsService.countSensorLogs(deviceId);
        return ResponseEntity.ok(count);
    }
}