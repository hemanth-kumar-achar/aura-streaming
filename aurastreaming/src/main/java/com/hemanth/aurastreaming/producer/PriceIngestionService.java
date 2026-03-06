package com.hemanth.aurastreaming.producer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class PriceIngestionService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final RestTemplate restTemplate;

    @Value("${goldapi.url}")
    private String apiUrl;

    @Value("${goldapi.key}")
    private String apiKey;

    private static final String TOPIC = "live-gold-prices";

    public PriceIngestionService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.restTemplate = new RestTemplate();
    }

    // Fetches price every 5 minutes (300000 ms) to avoid hitting free tier limits
    @Scheduled(fixedRate = 300000)
    public void fetchAndPublishPrice() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("x-access-token", apiKey);
            headers.set("Content-Type", "application/json");
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(apiUrl, HttpMethod.GET, entity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String priceJson = response.getBody();
                
                // Publish to Kafka
                kafkaTemplate.send(TOPIC, "XAU-INR", priceJson);
                System.out.println("Published to Kafka: " + priceJson);
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch/publish price: " + e.getMessage());
        }
    }
}