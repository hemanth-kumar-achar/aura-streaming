package com.hemanth.aurastreaming.controller;

import com.hemanth.aurastreaming.entity.GoldPriceEntity;
import com.hemanth.aurastreaming.repository.GoldPriceRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/gold")
public class PriceController {

    private final org.springframework.data.redis.core.StringRedisTemplate redisTemplate;
    private final GoldPriceRepository dbRepo;
    
    private static final String REDIS_KEY = "LATEST_GOLD_PRICE_INR";

    public PriceController(org.springframework.data.redis.core.StringRedisTemplate redisTemplate, GoldPriceRepository dbRepo) {
        this.redisTemplate = redisTemplate;
        this.dbRepo = dbRepo;
    }

    // ⚡ Fast Endpoint: Reads from Redis (O(1) time complexity)
    @GetMapping("/current")
    public ResponseEntity<String> getCurrentPrice() {
        String latestPrice = redisTemplate.opsForValue().get(REDIS_KEY);
        
        if (latestPrice == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(latestPrice);
    }

    // 🗄️ Historical Endpoint: Reads from MySQL
    @GetMapping("/history")
    public ResponseEntity<List<GoldPriceEntity>> getPriceHistory() {
        List<GoldPriceEntity> history = dbRepo.findAll();
        return ResponseEntity.ok(history);
    }
}