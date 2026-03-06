package com.hemanth.aurastreaming.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hemanth.aurastreaming.entity.GoldPriceEntity;
import com.hemanth.aurastreaming.repository.GoldPriceRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class PriceProcessingService {

    private final org.springframework.data.redis.core.StringRedisTemplate redisTemplate;
    private final GoldPriceRepository dbRepo;
    private final ObjectMapper objectMapper;

    private static final String REDIS_KEY = "LATEST_GOLD_PRICE_INR";

    // Constructor Injection (Best Practice)
    public PriceProcessingService(org.springframework.data.redis.core.StringRedisTemplate redisTemplate, 
                                  GoldPriceRepository dbRepo, 
                                  ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.dbRepo = dbRepo;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "live-gold-prices", groupId = "gold-price-group")
    public void consumePrice(String priceJson) {
        System.out.println("Consumed from Kafka: " + priceJson);

        try {
            // 1. Save to Redis for ultra-fast API retrieval (Overwrites old price)
            redisTemplate.opsForValue().set(REDIS_KEY, priceJson);
            
            // 2. Parse JSON to extract specific fields for the database
            JsonNode rootNode = objectMapper.readTree(priceJson);
            Double price = rootNode.path("price").asDouble();
            String currency = rootNode.path("currency").asText();
            String metal = rootNode.path("metal").asText();

            // 3. Save to MySQL for historical charts
            GoldPriceEntity entity = new GoldPriceEntity();
            entity.setSymbol(metal + "-" + currency); // e.g., "XAU-INR"
            entity.setPrice(price);
            entity.setCurrency(currency);
            entity.setFetchedAt(LocalDateTime.now());
            
            dbRepo.save(entity);
            System.out.println("Saved historical price to MySQL: " + price);

        } catch (Exception e) {
            System.err.println("Error processing price data: " + e.getMessage());
        }
    }
}