package com.medisense.service;

import com.medisense.dto.BlynkPinRequest;
import com.medisense.dto.BlynkRequest;
import com.medisense.entity.Blynk;
import com.medisense.entity.BlynkPin;
import com.medisense.entity.User;
import com.medisense.repository.BlynkPinRepository;
import com.medisense.repository.BlynkRepository;
import com.medisense.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BlynkService {

    private static final String BLYNK_UPDATE_URL = "https://blynk.cloud/external/api/update";

    // Nghỉ giữa 2 lần gửi chân (ms). Đặt 0 nếu không muốn nghỉ.
    private static final long PIN_DELAY_MS = 500;

    private final BlynkRepository blynkRepository;
    private final BlynkPinRepository pinRepository;
    private final UserRepository userRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public BlynkService(BlynkRepository blynkRepository, BlynkPinRepository pinRepository,
                        UserRepository userRepository) {
        this.blynkRepository = blynkRepository;
        this.pinRepository = pinRepository;
        this.userRepository = userRepository;
    }

    // ================= BLYNK =================
    @Transactional(readOnly = true)
    public List<Blynk> findByUser(Long userId) {
        return blynkRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Blynk findById(Long id) {
        return blynkRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy Blynk id=" + id));
    }

    @Transactional
    public Blynk create(BlynkRequest req) {
        if (blynkRepository.existsByBlynkToken(req.getBlynkToken())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Token Blynk đã tồn tại");
        }
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy user"));

        Blynk b = new Blynk();
        b.setUser(user);
        apply(b, req);
        b = blynkRepository.save(b);

        // Tạo sẵn 4 chân mặc định, người dùng có thể sửa/xóa sau
        addDefaultPin(b, "V0", "TEMPERATURE", "Nhiệt độ");
        addDefaultPin(b, "V1", "HUMIDITY", "Độ ẩm");
        addDefaultPin(b, "V2", "SOIL_MOISTURE", "Độ ẩm đất");
        addDefaultPin(b, "V3", "RAIN", "Mưa");
        return b;
    }

    @Transactional
    public Blynk update(Long id, BlynkRequest req) {
        Blynk b = findById(id);
        if (!b.getBlynkToken().equals(req.getBlynkToken())
                && blynkRepository.existsByBlynkToken(req.getBlynkToken())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Token Blynk đã tồn tại");
        }
        apply(b, req);
        return blynkRepository.save(b);
    }

    @Transactional
    public void delete(Long id) {
        if (!blynkRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy Blynk id=" + id);
        }
        blynkRepository.deleteById(id);   // chân bị xóa theo (ON DELETE CASCADE)
    }

    // ================= PIN =================
    @Transactional(readOnly = true)
    public List<BlynkPin> listPins(Long blynkId) {
        findById(blynkId);
        return pinRepository.findByBlynkIdOrderByVpin(blynkId);
    }

    @Transactional
    public BlynkPin addPin(Long blynkId, BlynkPinRequest req) {
        Blynk b = findById(blynkId);
        if (pinRepository.existsByBlynkIdAndVpin(blynkId, req.getVpin())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Chân " + req.getVpin() + " đã tồn tại");
        }
        BlynkPin p = new BlynkPin();
        p.setBlynk(b);
        applyPin(p, req);
        return pinRepository.save(p);
    }

    @Transactional
    public BlynkPin updatePin(Long pinId, BlynkPinRequest req) {
        BlynkPin p = pinRepository.findById(pinId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy chân"));
        if (!p.getVpin().equals(req.getVpin())
                && pinRepository.existsByBlynkIdAndVpin(p.getBlynk().getId(), req.getVpin())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Chân " + req.getVpin() + " đã tồn tại");
        }
        applyPin(p, req);
        return pinRepository.save(p);
    }

    @Transactional
    public void deletePin(Long pinId) {
        if (!pinRepository.existsById(pinId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy chân");
        }
        pinRepository.deleteById(pinId);
    }

    // ================= GỬI LÊN BLYNK =================
    @Transactional(readOnly = true)
    public void pushSensorData(Long id, BigDecimal temperature, BigDecimal humidity,
                               BigDecimal soilMoisture, Integer rain) {
        Blynk b = findById(id);
        if (!Boolean.TRUE.equals(b.getActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cấu hình Blynk đang tắt");
        }
        send(b, values(temperature, humidity, soilMoisture, rain));
    }

    @Transactional(readOnly = true)
    public void pushToUser(Long userId, BigDecimal temperature, BigDecimal humidity,
                           BigDecimal soilMoisture, Integer rain) {
        Map<String, BigDecimal> values = values(temperature, humidity, soilMoisture, rain);
        List<Blynk> configs = blynkRepository.findByUserIdAndActiveTrue(userId);

        if (configs.isEmpty()) {
            System.err.println("[Blynk] User " + userId + " chưa có cấu hình Blynk đang bật");
            return;
        }

        for (Blynk b : configs) {
            try {
                send(b, values);
            } catch (Exception e) {
                System.err.println("[Blynk] Gửi thất bại (blynk id=" + b.getId() + "): " + e.getMessage());
            }
        }
    }

    // Khóa sensor lưu trong bảng blynk_pins: TEMPERATURE, HUMIDITY, SOIL_MOISTURE, RAIN
    private Map<String, BigDecimal> values(BigDecimal temperature, BigDecimal humidity,
                                           BigDecimal soilMoisture, Integer rain) {
        Map<String, BigDecimal> m = new HashMap<>();
        m.put("TEMPERATURE", temperature);
        m.put("HUMIDITY", humidity);
        m.put("SOIL_MOISTURE", soilMoisture);
        m.put("RAIN", rain == null ? null : BigDecimal.valueOf(rain));
        return m;
    }

    /**
     * Gửi LẦN LƯỢT từng chân theo thứ tự V0, V1, V2, ...
     * Mỗi chân là một request riêng, chờ Blynk trả lời xong mới gửi chân kế tiếp.
     * Một chân lỗi chỉ được ghi log, các chân sau vẫn được gửi.
     */
    private void send(Blynk b, Map<String, BigDecimal> values) {
        List<BlynkPin> pins = pinRepository.findByBlynkIdAndActiveTrue(b.getId()).stream()
                .sorted(Comparator.comparingInt(p -> pinNumber(p.getVpin())))
                .toList();

        if (pins.isEmpty()) {
            System.err.println("[Blynk] Blynk id=" + b.getId() + " chưa có chân nào đang bật");
            return;
        }

        for (int i = 0; i < pins.size(); i++) {
            BlynkPin pin = pins.get(i);
            BigDecimal v = values.get(pin.getSensor());

            if (v == null) {
                System.err.println("[Blynk] Bỏ qua " + pin.getVpin() + ": không có giá trị cho " + pin.getSensor());
                continue;
            }

            URI uri = UriComponentsBuilder.fromHttpUrl(BLYNK_UPDATE_URL)
                    .queryParam("token", b.getBlynkToken())
                    .queryParam(pin.getVpin(), v.toPlainString())
                    .build().toUri();

            try {
                restTemplate.getForObject(uri, String.class);
                System.out.println("[Blynk] OK   " + pin.getVpin() + " = " + v.toPlainString());
            } catch (HttpStatusCodeException e) {
                // Blynk trả lỗi: in nguyên văn để biết lý do (ví dụ Invalid pin)
                System.err.println("[Blynk] LỖI  " + pin.getVpin() + ": HTTP "
                        + e.getStatusCode().value() + " - " + e.getResponseBodyAsString());
            } catch (Exception e) {
                System.err.println("[Blynk] LỖI  " + pin.getVpin() + ": " + e.getMessage());
            }

            // Nghỉ trước khi gửi chân kế tiếp
            if (PIN_DELAY_MS > 0 && i < pins.size() - 1) {
                try {
                    Thread.sleep(PIN_DELAY_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    // "V10" -> 10, để sắp V2 trước V10
    private int pinNumber(String vpin) {
        try {
            return Integer.parseInt(vpin.substring(1));
        } catch (Exception e) {
            return Integer.MAX_VALUE;
        }
    }

    // ================= HELPER =================
    private void apply(Blynk b, BlynkRequest req) {
        b.setName(req.getName());
        b.setBlynkToken(req.getBlynkToken());
        b.setActive(req.getActive() == null ? Boolean.TRUE : req.getActive());
    }

    private void applyPin(BlynkPin p, BlynkPinRequest req) {
        p.setVpin(req.getVpin());
        p.setSensor(req.getSensor());
        p.setLabel(req.getLabel());
        p.setActive(req.getActive() == null ? Boolean.TRUE : req.getActive());
    }

    private void addDefaultPin(Blynk b, String vpin, String sensor, String label) {
        BlynkPin p = new BlynkPin();
        p.setBlynk(b);
        p.setVpin(vpin);
        p.setSensor(sensor);
        p.setLabel(label);
        pinRepository.save(p);
    }
}