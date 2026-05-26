package com.re.exercise_05.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/wishes")
public class GenieController {

    // --- BIẾN TĨNH QUẢN LÝ TRẠNG THÁI ---
    private static int wishCount = 0;
    private static final int MAX_WISHES = 3;
    private static final List<WishLog> wishHistory = new ArrayList<>();

    // --- 1. CÁC LỚP MÔ HÌNH DỮ LIỆU (DTOs) ---
    static class WishRequest {
        private String itemName;
        public String getItemName() { return itemName; }
        public void setItemName(String itemName) { this.itemName = itemName; }
    }

    static class WishLog {
        private String timestamp;
        private String requestType;
        private String status;

        public WishLog(String requestType, String status) {
            this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            this.requestType = requestType;
            this.status = status;
        }
        public String getTimestamp() { return timestamp; }
        public String getRequestType() { return requestType; }
        public String getStatus() { return status; }
    }

    // --- 2. HÀM KIỂM TRA ĐIỀU ƯỚC ---
    private void processWishPrecondition(String wishType) {
        if (wishCount >= MAX_WISHES) {
            wishHistory.add(new WishLog(wishType, "Từ chối (403) - Hết lượt ước"));
            throw new OutOfWishesException("Thần đèn đã hết lượt ước!");
        }
    }

    // --- 3. CÁC API ENDPOINTS CHÍNH ---

    // Điều ước 1: Tạo ra tài sản mới (POST)
    @PostMapping("/wealth")
    public ResponseEntity<Map<String, String>> createWealth(@RequestBody(required = false) WishRequest request) {
        processWishPrecondition("Xin tài sản mới");

        if (request == null || request.getItemName() == null || request.getItemName().trim().isEmpty()) {
            wishHistory.add(new WishLog("Xin tài sản mới", "Từ chối (400) - Thiếu itemName"));
            throw new InvalidWishException("Bạn phải nói rõ bạn muốn xin tài sản gì (cần trường 'itemName')!");
        }

        wishCount++;
        wishHistory.add(new WishLog("Xin tài sản mới: " + request.getItemName(), "Thành công (201)"));

        Map<String, String> response = new HashMap<>();
        response.put("message", "BÙM! Thần đèn đã tạo ra [" + request.getItemName() + "] cho bạn!");
        response.put("wishesLeft", String.valueOf(MAX_WISHES - wishCount));

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Điều ước 2: Cải tạo trạng thái (PUT)
    @PutMapping("/transform")
    public ResponseEntity<Map<String, String>> transformItem(@RequestBody(required = false) WishRequest request) {
        processWishPrecondition("Phép thuật biến đổi");

        if (request == null || request.getItemName() == null) {
            wishHistory.add(new WishLog("Phép thuật biến đổi", "Từ chối (400) - Thiếu dữ liệu"));
            throw new InvalidWishException("Bạn cần cung cấp thông tin đồ vật muốn biến đổi!");
        }

        wishCount++;
        wishHistory.add(new WishLog("Biến đổi: " + request.getItemName(), "Thành công (200)"));

        Map<String, String> response = new HashMap<>();
        response.put("message", "Xong! [" + request.getItemName() + "] đã được Thần đèn phù phép rực rỡ!");
        response.put("wishesLeft", String.valueOf(MAX_WISHES - wishCount));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // Điều ước 3: Xin lời tiên tri (GET)
    @GetMapping("/fortune")
    public ResponseEntity<Map<String, String>> getFortune() {
        processWishPrecondition("Xin lời tiên tri");

        wishCount++;
        wishHistory.add(new WishLog("Xin lời tiên tri", "Thành công (200)"));

        Map<String, String> response = new HashMap<>();
        response.put("message", "Lời tiên tri: Bạn sẽ pass môn Java Web Service với điểm tối đa!");
        response.put("wishesLeft", String.valueOf(MAX_WISHES - wishCount));

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // Lấy lịch sử điều ước
    @GetMapping("/history")
    public ResponseEntity<List<WishLog>> getWishHistory() {
        return new ResponseEntity<>(wishHistory, HttpStatus.OK);
    }
}

// --- 4. TÙY CHỈNH NGOẠI LỆ & BẮT LỖI TOÀN CỤC ---

// Custom Exception khi hết lượt
class OutOfWishesException extends RuntimeException {
    public OutOfWishesException(String message) { super(message); }
}

// Custom Exception khi dữ liệu sai
class InvalidWishException extends RuntimeException {
    public InvalidWishException(String message) { super(message); }
}

// Lớp Global Exception Handler
@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(OutOfWishesException.class)
    public ResponseEntity<Map<String, String>> handleOutOfWishes(OutOfWishesException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("message", ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.FORBIDDEN); // Trả về 403
    }

    @ExceptionHandler(InvalidWishException.class)
    public ResponseEntity<Map<String, String>> handleInvalidWish(InvalidWishException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("message", ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST); // Trả về 400
    }
}
