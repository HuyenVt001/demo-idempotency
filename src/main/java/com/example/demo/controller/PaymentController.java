package com.example.demo.controller;

import com.example.demo.dto.ErrorResponse;
import com.example.demo.dto.PaymentRequest;
import com.example.demo.dto.PaymentResponse;
import com.example.demo.model.IdempotencyRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/v2/payments")
public class PaymentController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final long IDEMPOTENCY_TTL_HOURS = 24;

    @PostMapping("/pay")
    public ResponseEntity<Object> processPayment(
            @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey,
            @RequestBody PaymentRequest request) {

        String redisKey = "idemp:payment:" + idempotencyKey;

        IdempotencyRecord newRecord = new IdempotencyRecord("PROCESSING", null);

        Boolean isLocked = redisTemplate.opsForValue().setIfAbsent(redisKey, newRecord, IDEMPOTENCY_TTL_HOURS, TimeUnit.HOURS);

        if (Boolean.FALSE.equals(isLocked)) {
            IdempotencyRecord existingRecord = (IdempotencyRecord) redisTemplate.opsForValue().get(redisKey);

            if (existingRecord == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hệ thống Redis.");
            }

            if ("PROCESSING".equals(existingRecord.getStatus())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new ErrorResponse("Giao dịch đang được xử lý. Vui lòng không gửi lại và chờ trong giây lát."));
            } else {
                return ResponseEntity.ok(existingRecord.getResponse());
            }
        }

        try {
            Thread.sleep(3000);

            String transactionId = UUID.randomUUID().toString();
            PaymentResponse successResponse = new PaymentResponse(
                    transactionId,
                    "Thanh toán thành công " + request.getAmount() + " cho user " + request.getUserId()
            );

            IdempotencyRecord completedRecord = new IdempotencyRecord("COMPLETED", successResponse);
            redisTemplate.opsForValue().set(redisKey, completedRecord, IDEMPOTENCY_TTL_HOURS, TimeUnit.HOURS);

            return ResponseEntity.ok(successResponse);

        } catch (Exception e) {
            redisTemplate.delete(redisKey);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse("Lỗi xử lý thanh toán."));
        }
    }
}