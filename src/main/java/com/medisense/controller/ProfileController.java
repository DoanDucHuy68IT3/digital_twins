package com.medisense.controller;

import com.medisense.entity.User;
import com.medisense.repository.UserRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.LinkedHashMap;

@RestController
@CrossOrigin 
@RequestMapping("/api/profile")
public class ProfileController {

    private final UserRepository repo;

    public ProfileController(UserRepository repo) {
        this.repo = repo;
    }

    // GET: Lấy thông tin tài khoản
    @GetMapping("/{id}")
    public ResponseEntity<?> getProfile(@PathVariable Long id) {
        return repo.findById(id)
                .map(user -> ResponseEntity.ok(profile(user)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // PUT: Cập nhật tài khoản + Telegram
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProfile(
            @PathVariable Long id,
            @RequestBody Map<String, String> data
    ) {
        User user = repo.findById(id).orElse(null);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        if (data.containsKey("fullName"))
            user.setFullName(data.get("fullName"));

        if (data.containsKey("email"))
            user.setEmail(data.get("email"));

        if (data.containsKey("phone"))
            user.setPhone(data.get("phone"));

        if (data.containsKey("avatarUrl"))
            user.setAvatarUrl(data.get("avatarUrl"));

        if (data.containsKey("tokenTele"))
            user.setTokenTele(data.get("tokenTele"));

        if (data.containsKey("idChatTele"))
            user.setIdChatTele(data.get("idChatTele"));

        repo.save(user);

        return ResponseEntity.ok(profile(user));
    }

    // Chỉ trả thông tin cần thiết
    private Map<String, Object> profile(User user) {
        Map<String, Object> result = new LinkedHashMap<>();

        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("fullName", user.getFullName());
        result.put("email", user.getEmail());
        result.put("phone", user.getPhone());
        result.put("avatarUrl", user.getAvatarUrl());
        result.put("role", user.getRole());

        result.put("idChatTele", user.getIdChatTele());
        result.put("telegramConfigured",
                user.getTokenTele() != null
                && !user.getTokenTele().isBlank());

        return result;
    }
}